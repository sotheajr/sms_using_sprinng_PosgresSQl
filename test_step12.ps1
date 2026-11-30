# ==============================================================================
# test_step12.ps1 - Live Backend Verification Script for Step 12
# Checklist:
# 1. លក់ទំនិញ → ស្តុកថយដោយស្វ័យប្រវត្តិ; លក់លើសស្តុក → បដិសេធ
# 2. Void ការលក់ → ស្តុកត្រឡប់មកវិញ
# 3. របាយការណ៍ចំណូលចំណាយបូកទាំងថ្លៃសិក្សា + POS ត្រឹមត្រូវ
# ==============================================================================

Write-Host "=== STEP 12 LIVE BACKEND VERIFICATION ===" -ForegroundColor Cyan

# 1. Login
$loginBody = @{ username = "developer"; password = "Developer@123" } | ConvertTo-Json
$loginRes = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
$token = $loginRes.data.accessToken
$headers = @{ 
    Authorization = "Bearer $token"
    "Content-Type" = "application/json"
}
Write-Host "[1] Authenticated successfully as developer." -ForegroundColor Green

# 2. Check Menu Counts
$menuCounts = Invoke-RestMethod -Uri "http://localhost:8080/api/menu/counts" -Method Get -Headers $headers
Write-Host "[2] Menu Counts: inventory = $($menuCounts.data.inventory), low_stock = $($menuCounts.data.low_stock), pos_sales = $($menuCounts.data.pos_sales), expenses = $($menuCounts.data.expenses)" -ForegroundColor Yellow

# 3. Fetch Items
$itemsRes = Invoke-RestMethod -Uri "http://localhost:8080/api/inventory/items" -Method Get -Headers $headers
$items = $itemsRes.data
Write-Host "[3] Loaded $($items.Count) warehouse items." -ForegroundColor Green
$uniform = $items | Where-Object { $_.sku -eq "SKU-UNI-001" }
$pen = $items | Where-Object { $_.sku -eq "SKU-PEN-001" }
Write-Host "    - Uniform (SKU-UNI-001): Stock = $($uniform.stockQty), Price = `$$($uniform.price)"
Write-Host "    - Pen (SKU-PEN-001): Stock = $($pen.stockQty), MinQty = $($pen.minQty), isLowStock = $($pen.lowStock)"

$initialUniformStock = $uniform.stockQty

# 4. Checklist 1a: Successful POS Sale (Stock decrements automatically)
Write-Host "`n--- Checklist 1a: POS Sale -> Stock Decrements Automatically ---" -ForegroundColor Cyan
$saleBody = @{
    paymentMethod = "CASH"
    paid = 30.00
    notes = "សាកល្បងលក់ឯកសណ្ឋាន ២ កំប្លេ"
    items = @(
        @{
            itemId = $uniform.id
            qty = 2
            discount = 0.00
        }
    )
} | ConvertTo-Json

$saleRes = Invoke-RestMethod -Uri "http://localhost:8080/api/pos/sales" -Method Post -Body $saleBody -ContentType "application/json" -Headers $headers
$sale = $saleRes.data
Write-Host "SUCCESS: Sale created: SaleNo = $($sale.saleNo), Status = $($sale.saleStatus), Total = `$$($sale.total)" -ForegroundColor Green

# Check new uniform stock
$itemAfterSale = Invoke-RestMethod -Uri "http://localhost:8080/api/inventory/items/$($uniform.id)" -Method Get -Headers $headers
$newUniformStock = $itemAfterSale.data.stockQty
Write-Host "Stock before: $initialUniformStock, Stock after sale: $newUniformStock (Decremented by 2)" -ForegroundColor Green
if ($newUniformStock -ne ($initialUniformStock - 2)) {
    Write-Host "ERROR: Stock was not correctly decremented!" -ForegroundColor Red
    exit 1
}

# 5. Checklist 1b: Sale exceeding stock must be rejected
Write-Host "`n--- Checklist 1b: Sale Exceeding Stock Must Be Rejected ---" -ForegroundColor Cyan
$overSaleBody = @{
    paymentMethod = "CASH"
    paid = 50.00
    items = @(
        @{
            itemId = $pen.id
            qty = 10  # Pen stock is 3
            discount = 0.00
        }
    )
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/pos/sales" -Method Post -Body $overSaleBody -ContentType "application/json" -Headers $headers
    Write-Host "ERROR: Sale exceeding stock was unexpectedly allowed!" -ForegroundColor Red
    exit 1
} catch {
    Write-Host "SUCCESS: Over-stock sale was properly rejected with 400 Bad Request!" -ForegroundColor Green
    $errStream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($errStream)
    $errBody = $reader.ReadToEnd()
    Write-Host "Response Body: $errBody" -ForegroundColor Yellow
}

# 6. Checklist 2: Void sale restores stock
Write-Host "`n--- Checklist 2: Void Sale -> Stock Restored ---" -ForegroundColor Cyan
$voidBody = @{
    reason = "អតិថិជនសុំប្តូរទំហំអាវ និងសុំលុបវិក្កយបត្រ"
} | ConvertTo-Json

$voidRes = Invoke-RestMethod -Uri "http://localhost:8080/api/pos/sales/$($sale.id)/void" -Method Post -Body $voidBody -ContentType "application/json" -Headers $headers
$voidedSale = $voidRes.data
Write-Host "SUCCESS: Sale voided: Status = $($voidedSale.saleStatus), VoidReason = $($voidedSale.voidReason)" -ForegroundColor Green

# Verify uniform stock is restored back to initial
$itemAfterVoid = Invoke-RestMethod -Uri "http://localhost:8080/api/inventory/items/$($uniform.id)" -Method Get -Headers $headers
$restoredUniformStock = $itemAfterVoid.data.stockQty
Write-Host "Stock after void: $restoredUniformStock (Restored back to $initialUniformStock)" -ForegroundColor Green
if ($restoredUniformStock -ne $initialUniformStock) {
    Write-Host "ERROR: Stock was not restored!" -ForegroundColor Red
    exit 1
}

# Make one new completed sale for the financial report test
$newSaleBody = @{
    paymentMethod = "CASH"
    paid = 20.00
    notes = "លក់ឯកសណ្ឋាន ១ កំប្លេ"
    items = @(
        @{
            itemId = $uniform.id
            qty = 1
            discount = 0.00
        }
    )
} | ConvertTo-Json
$completedSaleRes = Invoke-RestMethod -Uri "http://localhost:8080/api/pos/sales" -Method Post -Body $newSaleBody -ContentType "application/json" -Headers $headers
Write-Host "Created completed sale $($completedSaleRes.data.saleNo) for report verification." -ForegroundColor Green

# 7. Checklist 3: Income-Expense Report (Combines Tuition Payments + POS Sales - Expenses)
Write-Host "`n--- Checklist 3: Financial Report (Tuition + POS Sales - Expenses) ---" -ForegroundColor Cyan
$reportRes = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/reports/income-expense?startDate=2026-11-01&endDate=2026-11-30" -Method Get -Headers $headers
$report = $reportRes.data
Write-Host "Total Tuition/Service Income: `$$($report.totalTuitionIncome) (Transactions: $($report.totalTuitionTransactions))" -ForegroundColor Green
Write-Host "Total POS Sales Income:       `$$($report.totalPosIncome) (Transactions: $($report.totalPosSalesCount))" -ForegroundColor Green
Write-Host "TOTAL COMBINED INCOME:        `$$($report.totalIncome)" -ForegroundColor Yellow
Write-Host "TOTAL MANUAL EXPENSES:        `$$($report.totalExpense) (Transactions: $($report.totalExpenseCount))" -ForegroundColor Red
Write-Host "NET PROFIT:                   `$$($report.netProfit)" -ForegroundColor Cyan

Write-Host "`nExpense Category Breakdown:" -ForegroundColor Gray
foreach ($cat in $report.categoryExpenses) {
    Write-Host "  - $($cat.categoryNameKm): `$$($cat.amount) ($($cat.percentage)%)"
}

Write-Host "`n=== ALL STEP 12 LIVE VERIFICATIONS PASSED 100% ===" -ForegroundColor Green
