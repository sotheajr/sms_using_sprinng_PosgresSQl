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
Write-Host "Menu counts: bus=$($menu.data.bus), daycare=$($menu.data.daycare)"

Write-Host "`n=== 2. Test Bus Routes ==="
$routes = Invoke-RestMethod -Uri "http://localhost:8080/api/transport/bus/routes" -Method GET -Headers $headers
$routes.data | Select-Object id, name, vehiclePlate, driverNameKm, capacity, assignedCount, remainingSeats, monthlyFee | Format-Table

Write-Host "`n=== 3. Test Capacity Enforcement (Route 1 capacity=2, currently 1) ==="
# Assign student 3 (STU-2026-0003) -> Should succeed (2/2)
$assignReq1 = @{
    studentId = 3
    routeId = 1
    stopId = 2
    startDate = "2026-11-01"
} | ConvertTo-Json
$res1 = Invoke-RestMethod -Uri "http://localhost:8080/api/transport/bus/assignments" -Method POST -Body $assignReq1 -Headers $headers
Write-Host "Assigned student 3 to Route 1 successfully. Status: $($res1.data.status)"

# Now try to assign student 4 (STU-2026-0004) to Route 1 -> Should FAIL because capacity is full (2/2)
try {
    $assignReq2 = @{
        studentId = 4
        routeId = 1
        stopId = 3
        startDate = "2026-11-01"
    } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/transport/bus/assignments" -Method POST -Body $assignReq2 -Headers $headers
    Write-Host "ERROR: Capacity limit was NOT enforced!"
} catch {
    Write-Host "SUCCESS: Capacity limit correctly enforced: $($_.Exception.Message)"
}

Write-Host "`n=== 4. Test Single Active Assignment Rule ==="
# Try to assign student 1 (already on Route 1) to Route 2 -> Should FAIL
try {
    $assignReq3 = @{
        studentId = 1
        routeId = 2
        stopId = 4
        startDate = "2026-11-01"
    } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/transport/bus/assignments" -Method POST -Body $assignReq3 -Headers $headers
    Write-Host "ERROR: Single active assignment rule was NOT enforced!"
} catch {
    Write-Host "SUCCESS: Single active assignment rule correctly enforced: $($_.Exception.Message)"
}

Write-Host "`n=== 5. Test Day Care Enrollments & Duplicate Rule ==="
$daycareList = Invoke-RestMethod -Uri "http://localhost:8080/api/daycare/enrollments" -Method GET -Headers $headers
$daycareList.data | Select-Object id, studentCode, studentNameKm, careType, monthlyFee, status | Format-Table

# Try to enroll student 2 again -> Should FAIL
try {
    $dcReq = @{
        studentId = 2
        careType = "OVERNIGHT"
        startDate = "2026-11-01"
        monthlyFee = 100.00
    } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/daycare/enrollments" -Method POST -Body $dcReq -Headers $headers
    Write-Host "ERROR: Duplicate daycare enrollment was NOT enforced!"
} catch {
    Write-Host "SUCCESS: Duplicate daycare enrollment correctly rejected: $($_.Exception.Message)"
}

Write-Host "`n=== 6. Test Day Care Daily Check-in/out Board ==="
$board = Invoke-RestMethod -Uri "http://localhost:8080/api/daycare/daily-board" -Method GET -Headers $headers
Write-Host "Board Date: $($board.data.logDate), Enrolled: $($board.data.totalEnrolled), Checked-In: $($board.data.checkedInCount), Checked-Out: $($board.data.checkedOutCount)"
$board.data.records | Select-Object studentCode, studentNameKm, careType, checkIn, checkOut, pickedUpBy, status | Format-Table

# Save new log (e.g. update check-in/out)
$logReq = @{
    studentId = 2
    logDate = (Get-Date).ToString("yyyy-MM-dd")
    checkIn = "08:00"
    checkOut = "17:30"
    pickedUpBy = "ឪពុក (លោក ស៊ុន កុសល)"
    note = "សិស្សសកម្ម និងរួសរាយ"
} | ConvertTo-Json
$logRes = Invoke-RestMethod -Uri "http://localhost:8080/api/daycare/logs" -Method POST -Body $logReq -Headers $headers
Write-Host "Updated Log: $($logRes.data.studentNameKm) - CheckIn: $($logRes.data.checkIn) - CheckOut: $($logRes.data.checkOut) - PickedUpBy: $($logRes.data.pickedUpBy)"

Write-Host "`n=== 7. Test Bulk Invoice Generation with Auto Bus & Daycare Lines ==="
# Generate bulk invoices for Class 1, Month 2026-12 (December)
$bulkReq = @{
    classId = 1
    academicYearId = 1
    billingMonth = "2026-12"
} | ConvertTo-Json
$bulkRes = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/invoices/bulk-generate" -Method POST -Body $bulkReq -Headers $headers
Write-Host "Bulk Result: $($bulkRes.data.message)"
Write-Host "Generated Invoices: $($bulkRes.data.generatedInvoiceNos -join ', ')"

# Query invoices for 2026-12 to verify lines
$invoicesDec = Invoke-RestMethod -Uri "http://localhost:8080/api/finance/invoices?billingMonth=2026-12" -Method GET -Headers $headers
foreach ($inv in $invoicesDec.data) {
    Write-Host "`nInvoice: $($inv.invoiceNo) for $($inv.studentNameKm) ($($inv.studentCode)) - Total: `$$($inv.totalAmount)"
    foreach ($line in $inv.lines) {
        Write-Host "   - Line: [$($line.serviceType)] $($line.description) : `$$($line.amount)"
    }
}
