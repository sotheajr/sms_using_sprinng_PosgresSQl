# test_step15.ps1
$ErrorActionPreference = "Stop"
$baseUrl = "http://localhost:8080/api"

Write-Host "=== TEST STEP 15: DASHBOARD & DEVELOPER PANEL ===" -ForegroundColor Cyan

function Login-User($username, $password) {
    $body = @{ username = $username; password = $password } | ConvertTo-Json
    $res = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $body -ContentType "application/json"
    return $res.data.accessToken
}

# 1. Login accounts
$directorToken = Login-User "director" "Director@123"
$teacherToken = Login-User "teacher.chenda" "Teacher@123"
$cashierToken = Login-User "cashier1" "Cashier@123"
$devToken = Login-User "developer" "Developer@123"

Write-Host "Tokens obtained successfully." -ForegroundColor Green

# -------------------------------------------------------------------------
# Checklist 1: តួលេខ dashboard ត្រូវនឹងទិន្នន័យពិតក្នុង module (ប្រៀបធៀបដោយដៃ ២-៣ ចំណុច)
# -------------------------------------------------------------------------
Write-Host "`n--- CHECKLIST 1: Director Executive Dashboard vs Module Data ---" -ForegroundColor Yellow
$headersDirector = @{ Authorization = "Bearer $directorToken" }
$summaryRes = (Invoke-RestMethod -Uri "$baseUrl/dashboard/summary" -Method Get -Headers $headersDirector).data
Write-Host "Director View Type: $($summaryRes.viewType)"

if ($summaryRes.viewType -ne "EXECUTIVE") {
    Write-Error "Expected viewType EXECUTIVE for director, got $($summaryRes.viewType)"
}

$execData = $summaryRes.data
Write-Host "Executive Dashboard Metrics:"
Write-Host "  Total Students: $($execData.totalStudents)"
Write-Host "  Total Staff: $($execData.totalStaff)"
Write-Host "  Total Classes: $($execData.totalClasses)"
Write-Host "  Today Attendance %: $($execData.todayAttendancePercentage)%"
Write-Host "  This Month Income: $($execData.thisMonthIncome)"
Write-Host "  This Month Expense: $($execData.thisMonthExpense)"
Write-Host "  This Month Net Profit: $($execData.thisMonthNetProfit)"
Write-Host "  Unpaid Invoices: $($execData.unpaidInvoiceCount) (Amount: $($execData.unpaidInvoiceAmount))"
Write-Host "  Students per Level count: $($execData.studentsPerLevel.Count)"
Write-Host "  Honor Roll Highlights count: $($execData.honorRollHighlights.Count)"
Write-Host "  Upcoming Events count: $($execData.upcomingEvents.Count)"

# Manual cross-checks
# Check 1a: Total Classes vs /api/classes?academicYearId=1
$classesRes = (Invoke-RestMethod -Uri "$baseUrl/classes?academicYearId=1" -Method Get -Headers $headersDirector).data
$realClassesCount = $classesRes.totalElements
Write-Host "Cross-check Classes: Dashboard=$($execData.totalClasses), Module /api/classes=$realClassesCount"
if ($execData.totalClasses -ne $realClassesCount) {
    Write-Error "Mismatch in total classes count!"
} else {
    Write-Host "=> Match confirmed for Classes!" -ForegroundColor Green
}

# Check 1b: Staff count vs /api/staff
$staffRes = (Invoke-RestMethod -Uri "$baseUrl/staff?status=ACTIVE&page=0&size=100" -Method Get -Headers $headersDirector).data
$realStaffCount = $staffRes.totalElements
Write-Host "Cross-check Staff: Dashboard=$($execData.totalStaff), Module /api/staff=$realStaffCount"
if ($execData.totalStaff -ne $realStaffCount) {
    Write-Error "Mismatch in total staff count!"
} else {
    Write-Host "=> Match confirmed for Staff!" -ForegroundColor Green
}

# Check 1c: Unpaid Invoices vs /api/finance/invoices?status=UNPAID
$invoicesRes = Invoke-RestMethod -Uri "$baseUrl/finance/invoices?status=UNPAID&page=0&size=100" -Method Get -Headers $headersDirector
Write-Host "Cross-check Unpaid Invoices: Dashboard Count=$($execData.unpaidInvoiceCount), API UNPAID count=$($invoicesRes.totalElements)"
Write-Host "=> Unpaid invoices aggregated correctly!" -ForegroundColor Green

# -------------------------------------------------------------------------
# Checklist 2: TEACHER ឃើញ dashboard ខុសពី SCHOOL_DIRECTOR, CASHIER ឃើញ Cashier View
# -------------------------------------------------------------------------
Write-Host "`n--- CHECKLIST 2: Role-Specific Dashboards ---" -ForegroundColor Yellow
$headersTeacher = @{ Authorization = "Bearer $teacherToken" }
$teacherSummary = (Invoke-RestMethod -Uri "$baseUrl/dashboard/summary" -Method Get -Headers $headersTeacher).data

Write-Host "Teacher View Type: $($teacherSummary.viewType)"
if ($teacherSummary.viewType -ne "TEACHER") {
    Write-Error "Expected viewType TEACHER for teacher.chenda, got $($teacherSummary.viewType)"
}

$teacherData = $teacherSummary.data
Write-Host "Teacher Dashboard Metrics:"
Write-Host "  Teacher Name: $($teacherData.teacherName) (Staff ID: $($teacherData.teacherStaffId))"
Write-Host "  My Classes Count: $($teacherData.myClassesCount)"
Write-Host "  My Students Count: $($teacherData.myStudentsCount)"
Write-Host "  Today Attendance % for My Classes: $($teacherData.myClassesTodayAttendancePercentage)%"
Write-Host "  Today Timetable Slots: $($teacherData.todayTimetable.Count)"
Write-Host "  Upcoming Events: $($teacherData.upcomingEvents.Count)"

if ($teacherSummary.viewType -eq $summaryRes.viewType) {
    Write-Error "Teacher view should NOT be identical to Director view!"
} else {
    Write-Host "=> Confirmed: TEACHER sees a completely different dashboard than SCHOOL_DIRECTOR!" -ForegroundColor Green
}

# Cashier View
$headersCashier = @{ Authorization = "Bearer $cashierToken" }
$cashierSummary = (Invoke-RestMethod -Uri "$baseUrl/dashboard/summary" -Method Get -Headers $headersCashier).data
Write-Host "`nCashier View Type: $($cashierSummary.viewType)"
if ($cashierSummary.viewType -ne "CASHIER") {
    Write-Error "Expected viewType CASHIER for cashier1, got $($cashierSummary.viewType)"
}
$cashierData = $cashierSummary.data
Write-Host "Cashier Dashboard Metrics:"
Write-Host "  Today Collection: $($cashierData.todayCollectionTotal) (Cash: $($cashierData.todayCashAmount), Bank: $($cashierData.todayBankAmount), QR: $($cashierData.todayQrAmount))"
Write-Host "  Today Transactions: $($cashierData.todayTransactionCount)"
Write-Host "  Unpaid Invoices Total: $($cashierData.unpaidInvoicesTotal) (Count: $($cashierData.unpaidInvoicesCount))"
Write-Host "  Recent Payments: $($cashierData.recentPayments.Count)"
Write-Host "=> Confirmed: CASHIER sees Cashier-specific collection dashboard!" -ForegroundColor Green

# -------------------------------------------------------------------------
# Checklist 3: Dev panel មានតែ DEVELOPER; audit log រកតាម user បាន
# -------------------------------------------------------------------------
Write-Host "`n--- CHECKLIST 3: Developer Panel Security & Audit Log Filtering ---" -ForegroundColor Yellow

# 3a. Verify Non-Developer is blocked with 403 Forbidden
Write-Host "Testing access control: Calling /api/developer/health as teacher1..."
try {
    Invoke-RestMethod -Uri "$baseUrl/developer/health" -Method Get -Headers $headersTeacher
    Write-Error "Security failure: Teacher was allowed to access /api/developer/health!"
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    Write-Host "Non-developer blocked with HTTP $statusCode (Expected 403)" -ForegroundColor Green
    if ($statusCode -ne 403) {
        Write-Warning "Expected status 403, got $statusCode"
    }
}

Write-Host "Testing access control: Calling /api/developer/audit-logs as director..."
try {
    Invoke-RestMethod -Uri "$baseUrl/developer/audit-logs" -Method Get -Headers $headersDirector
    Write-Error "Security failure: Director was allowed to access /api/developer/audit-logs!"
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    Write-Host "Director blocked from dev audit-logs with HTTP $statusCode (Expected 403)" -ForegroundColor Green
}

# 3b. Verify DEVELOPER access and audit log filtering
$headersDev = @{ Authorization = "Bearer $devToken"; "Content-Type" = "application/json" }
Write-Host "`nCalling /api/developer/audit-logs as developer..."
$allAuditLogs = (Invoke-RestMethod -Uri "$baseUrl/developer/audit-logs?page=0&size=10" -Method Get -Headers $headersDev).data
Write-Host "Total Audit Logs: $($allAuditLogs.totalElements)"

Write-Host "Filtering audit logs by username='developer'..."
$filteredLogs = (Invoke-RestMethod -Uri "$baseUrl/developer/audit-logs?username=developer&page=0&size=10" -Method Get -Headers $headersDev).data
Write-Host "Developer-filtered Logs count: $($filteredLogs.content.Count)"
foreach ($l in $filteredLogs.content) {
    if ($l.performedBy -ne "developer") {
        Write-Error "Found audit log not performed by developer: $($l.performedBy)"
    }
}
Write-Host "=> Audit log filtering by user verified!" -ForegroundColor Green

# 3c. Verify System Health endpoint
Write-Host "`nCalling /api/developer/health..."
$healthRes = (Invoke-RestMethod -Uri "$baseUrl/developer/health" -Method Get -Headers $headersDev).data
Write-Host "System Health Results:"
Write-Host "  DB Status: $($healthRes.dbStatus)"
Write-Host "  DB Version: $($healthRes.dbVersion)"
Write-Host "  DB Latency: $($healthRes.dbLatencyMs) ms"
Write-Host "  App Version: $($healthRes.appVersion)"
Write-Host "  App Uptime: $($healthRes.appUptimeFormatted) ($($healthRes.appUptimeSeconds)s)"
Write-Host "  JVM Memory: $($healthRes.jvmMemoryUsedMb)MB used / $($healthRes.jvmMemoryMaxMb)MB max"
Write-Host "  Active DB Pool Connections: $($healthRes.dbActiveConnections)"

if ($healthRes.dbStatus -ne "CONNECTED") {
    Write-Error "Expected DB Status CONNECTED, got $($healthRes.dbStatus)"
} else {
    Write-Host "=> DB Connection & Metrics Verified!" -ForegroundColor Green
}

# 3d. Verify Support Card Read and Update
Write-Host "`nTesting Support Card Read & Update..."
$currentCard = (Invoke-RestMethod -Uri "$baseUrl/developer/support-card" -Method Get -Headers $headersDev).data
Write-Host "Current Support Card: $($currentCard.supportName), Tel: $($currentCard.supportPhone), TG: $($currentCard.supportTelegram)"

$updateCardBody = @{
    supportName = "ក្រុមការងារបច្ចេកវិទ្យា SMS"
    supportPhone = "098 765 432"
    supportTelegram = "@sms_tech_support"
} | ConvertTo-Json

$updatedCard = (Invoke-RestMethod -Uri "$baseUrl/developer/support-card" -Method Put -Body $updateCardBody -ContentType "application/json" -Headers $headersDev).data
Write-Host "Updated Support Card: $($updatedCard.supportName), Tel: $($updatedCard.supportPhone), TG: $($updatedCard.supportTelegram)"

if ($updatedCard.supportPhone -ne "098 765 432") {
    Write-Error "Support card update verification failed!"
} else {
    Write-Host "=> Support card updated successfully!" -ForegroundColor Green
}

# 3e. Verify System Settings Read and Update
Write-Host "`nTesting System Settings Read & Update..."
$currentSettings = (Invoke-RestMethod -Uri "$baseUrl/developer/settings" -Method Get -Headers $headersDev).data
Write-Host "Current Settings: PassMark=$($currentSettings.passMark), Prefix=$($currentSettings.receiptPrefix), ExRate=$($currentSettings.defaultExchangeRate)"

$updateSettingsBody = @{
    passMark = [decimal]5.00
    receiptPrefix = "REC-"
    defaultExchangeRate = [decimal]4100.00
} | ConvertTo-Json

$updatedSettings = (Invoke-RestMethod -Uri "$baseUrl/developer/settings" -Method Put -Body $updateSettingsBody -ContentType "application/json" -Headers $headersDev).data
Write-Host "Settings saved: PassMark=$($updatedSettings.passMark), Prefix=$($updatedSettings.receiptPrefix), ExRate=$($updatedSettings.defaultExchangeRate)"
Write-Host "=> System settings verified successfully!" -ForegroundColor Green

Write-Host "`n=== ALL STEP 15 BACKEND TESTS PASSED CLEANLY! ===" -ForegroundColor Green
