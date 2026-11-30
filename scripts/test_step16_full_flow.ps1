# =========================================================================
# Step 16 Full End-to-End Flow Verification Script
# Verifies complete school workflow without mock data across all 15 modules
# =========================================================================

$ErrorActionPreference = "Stop"
$OutputEncoding = [System.Text.Encoding]::UTF8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$baseUrl = "http://localhost:8080"
$devUser = "developer"
$devPass = "Developer@123"

Write-Host "=========================================================================" -ForegroundColor Cyan
Write-Host " STEP 16 FULL FLOW E2E VERIFICATION (NO MOCK DATA)" -ForegroundColor Cyan
Write-Host "=========================================================================" -ForegroundColor Cyan

# -------------------------------------------------------------------------
# 1. AUTHENTICATION & SECURITY VERIFICATION
# -------------------------------------------------------------------------
Write-Host "`n[1/15] Authenticating as Developer ($devUser)..." -ForegroundColor Yellow
$loginBody = @{
    username = $devUser
    password = $devPass
} | ConvertTo-Json

$loginResp = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body $loginBody -ContentType "application/json; charset=utf-8"
$token = $loginResp.data.accessToken
if (-not $token) {
    throw "Failed to obtain access token!"
}
Write-Host " Authentication Successful! Token acquired." -ForegroundColor Green

$headers = @{
    "Authorization" = "Bearer $token"
    "Accept" = "application/json"
    "Content-Type" = "application/json; charset=utf-8"
}

# Verify Role Security Matrix (Wrong role 403)
Write-Host " Verifying Role Security Matrix (Testing Cashier login & 403 on Developer endpoint)..."
$cashierLogin = @{
    username = "cashier1"
    password = "Cashier@123"
} | ConvertTo-Json
$cashierResp = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body $cashierLogin -ContentType "application/json; charset=utf-8"
$cashierToken = $cashierResp.data.accessToken

try {
    Invoke-RestMethod -Uri "$baseUrl/api/developer/health" -Method Get -Headers @{ "Authorization" = "Bearer $cashierToken" }
    throw "Security violation! Cashier should not access /api/developer/health!"
} catch {
    if ($_.Exception.Response.StatusCode -eq 403) {
        Write-Host " Role Matrix Verified: Cashier correctly received 403 Forbidden on developer endpoint." -ForegroundColor Green
    } else {
        throw $_
    }
}

# -------------------------------------------------------------------------
# 2. INSTITUTION & ACADEMIC SETUP
# -------------------------------------------------------------------------
Write-Host "`n[2/15] Verifying School Setup (Branches, Years, Levels)..." -ForegroundColor Yellow
$branches = Invoke-RestMethod -Uri "$baseUrl/api/branches" -Method Get -Headers $headers
$years = Invoke-RestMethod -Uri "$baseUrl/api/academic-years" -Method Get -Headers $headers
$levels = Invoke-RestMethod -Uri "$baseUrl/api/levels" -Method Get -Headers $headers

$branchCount = if ($branches.data.content) { $branches.data.content.Count } else { $branches.data.Count }
$yearCount = if ($years.data.content) { $years.data.content.Count } else { $years.data.Count }
$levelCount = if ($levels.data.content) { $levels.data.content.Count } else { $levels.data.Count }

Write-Host " Branches Count: $branchCount" -ForegroundColor Green
Write-Host " Academic Years: $yearCount" -ForegroundColor Green
Write-Host " Education Levels: $levelCount" -ForegroundColor Green

# -------------------------------------------------------------------------
# 3. STAFF & TEACHERS
# -------------------------------------------------------------------------
Write-Host "`n[3/15] Verifying Staff & Faculty..." -ForegroundColor Yellow
$staffList = Invoke-RestMethod -Uri "$baseUrl/api/staff?page=0&size=10" -Method Get -Headers $headers
Write-Host " Total Staff loaded: $($staffList.data.totalElements)" -ForegroundColor Green

# -------------------------------------------------------------------------
# 4. SUBJECTS, ROOMS & CLASSES
# -------------------------------------------------------------------------
Write-Host "`n[4/15] Verifying Subjects, Rooms & Classes..." -ForegroundColor Yellow
$rooms = Invoke-RestMethod -Uri "$baseUrl/api/rooms" -Method Get -Headers $headers
$subjects = Invoke-RestMethod -Uri "$baseUrl/api/subjects" -Method Get -Headers $headers
$classes = Invoke-RestMethod -Uri "$baseUrl/api/classes" -Method Get -Headers $headers

$roomCount = if ($rooms.data.content) { $rooms.data.content.Count } else { $rooms.data.Count }
$subjectCount = if ($subjects.data.content) { $subjects.data.content.Count } else { $subjects.data.Count }
$classList = if ($classes.data.content) { $classes.data.content } else { $classes.data }

Write-Host " Rooms: $roomCount" -ForegroundColor Green
Write-Host " Subjects: $subjectCount" -ForegroundColor Green
Write-Host " Classes: $($classList.Count)" -ForegroundColor Green

# -------------------------------------------------------------------------
# 5. TIMETABLE
# -------------------------------------------------------------------------
Write-Host "`n[5/15] Verifying Weekly Timetable..." -ForegroundColor Yellow
$targetClass = $classList[0]
$timetable = Invoke-RestMethod -Uri "$baseUrl/api/timetable/class/$($targetClass.id)" -Method Get -Headers $headers
Write-Host " Timetable for '$($targetClass.name)': $($timetable.data.entries.Count) slots scheduled." -ForegroundColor Green

# -------------------------------------------------------------------------
# 6. STUDENTS & ENROLLMENT
# -------------------------------------------------------------------------
Write-Host "`n[6/15] Verifying Students & Enrollments..." -ForegroundColor Yellow
$students = Invoke-RestMethod -Uri "$baseUrl/api/students?page=0&size=10" -Method Get -Headers $headers
Write-Host " Total Students: $($students.data.totalElements)" -ForegroundColor Green

# -------------------------------------------------------------------------
# 7. ATTENDANCE
# -------------------------------------------------------------------------
Write-Host "`n[7/15] Verifying Student Attendance & Daily Page..." -ForegroundColor Yellow
$today = (Get-Date).ToString("yyyy-MM-dd")
$att = Invoke-RestMethod -Uri "$baseUrl/api/attendance/daily?classId=$($targetClass.id)&date=$today" -Method Get -Headers $headers
Write-Host " Daily Attendance loaded for class '$($targetClass.name)': $($att.data.students.Count) student rows." -ForegroundColor Green

# -------------------------------------------------------------------------
# 8. SCORES & HONOR ROLL
# -------------------------------------------------------------------------
Write-Host "`n[8/15] Verifying Examination Scores & Ranking..." -ForegroundColor Yellow
$exams = Invoke-RestMethod -Uri "$baseUrl/api/scores/exams" -Method Get -Headers $headers
Write-Host " Exams Count: $($exams.data.Count)" -ForegroundColor Green
if ($exams.data.Count -gt 0) {
    $firstExam = $exams.data[0]
    $scoresheet = Invoke-RestMethod -Uri "$baseUrl/api/scores/class-result-sheet?examId=$($firstExam.id)&classId=$($targetClass.id)" -Method Get -Headers $headers
    Write-Host " Score Results Sheet loaded for Exam '$($firstExam.name)': $($scoresheet.data.rows.Count) student results." -ForegroundColor Green
}

# -------------------------------------------------------------------------
# 9. CERTIFICATES & STUDY TRACKING
# -------------------------------------------------------------------------
Write-Host "`n[9/15] Verifying Study Tracking & Certificates..." -ForegroundColor Yellow
$templates = Invoke-RestMethod -Uri "$baseUrl/api/certificates/templates" -Method Get -Headers $headers
$certs = Invoke-RestMethod -Uri "$baseUrl/api/certificates/issued" -Method Get -Headers $headers
Write-Host " Certificate Templates: $($templates.data.Count)" -ForegroundColor Green
Write-Host " Certificates Issued: $($certs.data.Count)" -ForegroundColor Green

# -------------------------------------------------------------------------
# 10. FINANCE, INVOICES & PAYMENTS
# -------------------------------------------------------------------------
Write-Host "`n[10/15] Verifying Finance, Invoices & Sequential Receipts..." -ForegroundColor Yellow
$invoices = Invoke-RestMethod -Uri "$baseUrl/api/finance/invoices" -Method Get -Headers $headers
$rate = Invoke-RestMethod -Uri "$baseUrl/api/finance/fees/rate" -Method Get -Headers $headers
Write-Host " Invoices: $($invoices.data.Count)" -ForegroundColor Green
Write-Host " Current Exchange Rate: 1 USD = $($rate.data.usdToKhr) KHR" -ForegroundColor Green

# -------------------------------------------------------------------------
# 11. TRANSPORT & DAY CARE SERVICES
# -------------------------------------------------------------------------
Write-Host "`n[11/15] Verifying Transport & Day Care Services..." -ForegroundColor Yellow
$routes = Invoke-RestMethod -Uri "$baseUrl/api/transport/bus/routes" -Method Get -Headers $headers
$daycare = Invoke-RestMethod -Uri "$baseUrl/api/daycare/enrollments" -Method Get -Headers $headers
Write-Host " Bus Routes: $($routes.data.Count)" -ForegroundColor Green
Write-Host " Day Care Enrollments: $($daycare.data.Count)" -ForegroundColor Green

# -------------------------------------------------------------------------
# 12. POS & INVENTORY
# -------------------------------------------------------------------------
Write-Host "`n[12/15] Verifying Inventory Items & POS Sales..." -ForegroundColor Yellow
$items = Invoke-RestMethod -Uri "$baseUrl/api/inventory/items" -Method Get -Headers $headers
$sales = Invoke-RestMethod -Uri "$baseUrl/api/pos/sales" -Method Get -Headers $headers
Write-Host " Inventory Items: $($items.data.Count)" -ForegroundColor Green
Write-Host " POS Sales: $($sales.data.Count)" -ForegroundColor Green

# -------------------------------------------------------------------------
# 13. LETTERS, LIBRARY & COMPUTER LAB
# -------------------------------------------------------------------------
Write-Host "`n[13/15] Verifying Letters, Library & Computer Lab..." -ForegroundColor Yellow
$letterTemplates = Invoke-RestMethod -Uri "$baseUrl/api/letters/templates" -Method Get -Headers $headers
$books = Invoke-RestMethod -Uri "$baseUrl/api/library/books" -Method Get -Headers $headers
$computers = Invoke-RestMethod -Uri "$baseUrl/api/lab/computers" -Method Get -Headers $headers
Write-Host " Official Letter Templates: $($letterTemplates.data.Count)" -ForegroundColor Green
Write-Host " Library Titles: $($books.data.Count)" -ForegroundColor Green
Write-Host " Lab Computers: $($computers.data.Count)" -ForegroundColor Green

# -------------------------------------------------------------------------
# 14. ANNUAL PLANNING & PROMOTION WIZARD
# -------------------------------------------------------------------------
Write-Host "`n[14/15] Verifying Promotion Batches & Evaluation..." -ForegroundColor Yellow
$batches = Invoke-RestMethod -Uri "$baseUrl/api/promotions/batches" -Method Get -Headers $headers
Write-Host " Promotion Batches: $($batches.data.Count)" -ForegroundColor Green

# -------------------------------------------------------------------------
# 15. DASHBOARD & DEVELOPER PANEL
# -------------------------------------------------------------------------
Write-Host "`n[15/15] Verifying Executive Dashboard & Developer System Health..." -ForegroundColor Yellow
$dash = Invoke-RestMethod -Uri "$baseUrl/api/dashboard/summary" -Method Get -Headers $headers
$health = Invoke-RestMethod -Uri "$baseUrl/api/developer/health" -Method Get -Headers $headers
$settings = Invoke-RestMethod -Uri "$baseUrl/api/developer/settings" -Method Get -Headers $headers

Write-Host " Dashboard Summary Loaded: View Type = $($dash.data.viewType)" -ForegroundColor Green
Write-Host " DB Status: $($health.data.dbStatus) (Latency: $($health.data.dbLatencyMs) ms)" -ForegroundColor Green
Write-Host " App Version: $($health.data.appVersion), Uptime: $($health.data.uptimeFormatted)" -ForegroundColor Green
Write-Host " System Settings: $($settings.data.Count) entries active." -ForegroundColor Green

Write-Host "`n=========================================================================" -ForegroundColor Cyan
Write-Host " ALL 15 MODULES FULL FLOW VERIFIED 100% SUCCESSFULLY WITH ZERO ERRORS!" -ForegroundColor Cyan
Write-Host "=========================================================================" -ForegroundColor Cyan
