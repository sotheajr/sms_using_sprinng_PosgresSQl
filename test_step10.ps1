$loginBody = @{
    username = "developer"
    password = "Developer@123"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method POST -Body $loginBody -ContentType "application/json"
$token = $loginResponse.data.accessToken
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

Write-Host "=== 1. Test Menu Counts ==="
$menu = Invoke-RestMethod -Uri "http://localhost:8080/api/menu/counts" -Method GET -Headers $headers
$menu.data | ConvertTo-Json

Write-Host "`n=== 2. Test Fee Setup & Exchange Rate ==="
$rate = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/fees/rate" -Method GET -Headers $headers
Write-Host "Current Exchange Rate: 1 USD = $($rate.data.usdToKhr) KHR"

$fees = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/fees/items" -Method GET -Headers $headers
Write-Host "Fee Items count: $($fees.data.Count)"
$fees.data | Select-Object code, nameKm, feeType, amount, currency | Format-Table

Write-Host "`n=== 3. Test Bulk Invoice Generation (Class 1, Month 2026-11) ==="
$bulkBody = @{
    classId = 1
    academicYearId = 1
    billingMonth = "2026-11"
} | ConvertTo-Json

$bulkRes = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/invoices/bulk-generate" -Method POST -Headers $headers -Body $bulkBody
Write-Host "Result 1: Generated = $($bulkRes.data.generatedCount), Skipped = $($bulkRes.data.skippedCount), Message = $($bulkRes.data.message)"

Write-Host "`n=== 4. Test Duplicate Prevention (Run Again for same Class & Month) ==="
$bulkRes2 = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/invoices/bulk-generate" -Method POST -Headers $headers -Body $bulkBody
Write-Host "Result 2: Generated = $($bulkRes2.data.generatedCount), Skipped = $($bulkRes2.data.skippedCount), Message = $($bulkRes2.data.message)"

Write-Host "`n=== 5. Test Payment Validation & Partial Payments ==="
$invoices = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/invoices?classId=1&billingMonth=2026-11" -Method GET -Headers $headers
$firstInv = $invoices.data[0]
Write-Host "Selected Invoice: $($firstInv.invoiceNo) for Student $($firstInv.studentNameKm) - Balance: $($firstInv.balanceAmount)"

# Try to overpay by $50
Write-Host "Trying overpayment ($($firstInv.balanceAmount + 50))..."
try {
    $overpayBody = @{
        invoiceId = $firstInv.id
        amount = $firstInv.balanceAmount + 50
        paymentMethod = "CASH"
        note = "បង់លើស"
    } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/finance/payments" -Method POST -Headers $headers -Body $overpayBody
    Write-Host "ERROR: Overpayment was NOT rejected!"
} catch {
    Write-Host "SUCCESS: Overpayment rejected: $($_.Exception.Message)"
}

# Pay partial ($25.00)
Write-Host "`nMaking partial payment ($25.00)..."
$partialBody = @{
    invoiceId = $firstInv.id
    amount = 25.00
    paymentMethod = "CASH"
    note = "បង់មួយចំណែក"
} | ConvertTo-Json
$pay1 = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/payments" -Method POST -Headers $headers -Body $partialBody
Write-Host "Receipt 1: $($pay1.data.receiptNo) - Paid: $($pay1.data.amountPaid) - Remaining: $($pay1.data.remainingBalance) - Currency: $($pay1.data.currency)"

# Complete remaining balance
Write-Host "`nPaying remaining balance ($($pay1.data.remainingBalance))..."
$completeBody = @{
    invoiceId = $firstInv.id
    amount = $pay1.data.remainingBalance
    paymentMethod = "QR"
    note = "បង់បង្គ្រប់តាម KHQR"
} | ConvertTo-Json
$pay2 = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/payments" -Method POST -Headers $headers -Body $completeBody
Write-Host "Receipt 2: $($pay2.data.receiptNo) - Paid: $($pay2.data.amountPaid) - Remaining: $($pay2.data.remainingBalance)"

Write-Host "`n=== 6. Test Printable Khmer Receipt ==="
$receipt = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/payments/receipts/$($pay1.data.receiptNo)" -Method GET -Headers $headers
Write-Host "Receipt Details:"
Write-Host "School: $($receipt.data.schoolNameKm)"
Write-Host "Receipt No: $($receipt.data.receiptNo) | Invoice: $($receipt.data.invoiceNo)"
Write-Host "Student: $($receipt.data.studentNameKm) ($($receipt.data.studentCode)) - Class: $($receipt.data.className)"
Write-Host "Amount Paid: `$$($receipt.data.amountPaid) (KHR $($receipt.data.amountKhr)) - Method: $($receipt.data.paymentMethod)"
Write-Host "Lines in Invoice: $($receipt.data.invoiceLines.Count)"

Write-Host "`n=== 7. Test Student Statement ==="
$stmt = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/payments/statement/$($firstInv.studentId)" -Method GET -Headers $headers
Write-Host "Student Statement for: $($stmt.data.studentNameKm)"
Write-Host "Total Invoiced: `$$($stmt.data.totalInvoiced) | Total Paid: `$$($stmt.data.totalPaid) | Current Balance: `$$($stmt.data.currentBalance)"
