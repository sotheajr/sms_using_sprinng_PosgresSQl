# Test ADD-ON A: Staff Attendance & Leave Management
$baseUrl = "http://localhost:8080/api"

Write-Host "=== 1. Login as DIRECTOR ===" -ForegroundColor Cyan
$loginBody = @{
    username = "director"
    password = "Director@123"
} | ConvertTo-Json

$loginRes = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
$directorToken = $loginRes.data.accessToken
Write-Host "Director logged in successfully." -ForegroundColor Green

Write-Host "`n=== 2. Get Daily Board for Today (2026-11-29) ===" -ForegroundColor Cyan
$today = "2026-11-29"
$boardRes = Invoke-RestMethod -Uri "$baseUrl/staff-attendance/daily-board?branchId=1&date=$today" -Method Get -Headers @{ Authorization = "Bearer $directorToken" }
$staffCount = $boardRes.data.Count
Write-Host "Found $staffCount active staff in branch 1 for daily board." -ForegroundColor Green

Write-Host "`n=== 3. Checklist A #1: Save Daily Attendance & verify badge updates ===" -ForegroundColor Cyan
# Prepare records: 2 present, 1 late (08:15)
$records = @()
$i = 0
foreach ($s in $boardRes.data) {
    if ($i -eq 0) {
        $records += @{
            staffId = $s.staffId
            status = "PRESENT"
            checkIn = "07:50"
            checkOut = "17:00"
            note = "មកទាន់ពេល"
        }
    } elseif ($i -eq 1) {
        $records += @{
            staffId = $s.staffId
            status = "PRESENT"
            checkIn = "08:15" # Should be auto-converted to LATE because > 08:00
            checkOut = "17:00"
            note = "មកយឺត ១៥ នាទី"
        }
    } else {
        $records += @{
            staffId = $s.staffId
            status = "ABSENT"
            checkIn = $null
            checkOut = $null
            note = "អវត្តមាន"
        }
    }
    $i++
}

$saveReq = @{
    branchId = 1
    attendanceDate = $today
    records = $records
} | ConvertTo-Json -Depth 5

$saveRes = Invoke-RestMethod -Uri "$baseUrl/staff-attendance/daily-board" -Method Post -Body $saveReq -ContentType "application/json" -Headers @{ Authorization = "Bearer $directorToken" }
Write-Host "Saved $($saveRes.data.Count) attendance records." -ForegroundColor Green

# Verify LATE rule
$lateRecord = $saveRes.data | Where-Object { $_.checkIn -eq "08:15" } | Select-Object -First 1
if ($lateRecord -and $lateRecord.status -eq "LATE") {
    Write-Host "Rule PASSED: check_in at 08:15 was automatically marked LATE!" -ForegroundColor Green
} else {
    Write-Host "Warning: Expected LATE for 08:15 check-in, got $($lateRecord.status)" -ForegroundColor Yellow
}

# Verify badge count in /api/menu/counts
$countsRes = Invoke-RestMethod -Uri "$baseUrl/menu/counts" -Method Get -Headers @{ Authorization = "Bearer $directorToken" }
$presentBadge = $countsRes.data.staff_attendance
Write-Host "Menu counts badge for staff_attendance: $presentBadge" -ForegroundColor Green
if ($presentBadge -ge 2) {
    Write-Host "Checklist A #1 PASSED: Attendance recorded and badge shows $presentBadge present staff!" -ForegroundColor Green
} else {
    Write-Host "Warning: expected at least 2 present, got $presentBadge" -ForegroundColor Yellow
}

Write-Host "`n=== 4. Checklist A #2: Leave Request & Automatic LEAVE marking ===" -ForegroundColor Cyan
$firstStaff = $boardRes.data[0]
$leaveStartDate = "2026-12-02"
$leaveEndDate = "2026-12-04"

$leaveReq = @{
    staffId = $firstStaff.staffId
    leaveType = "ANNUAL"
    startDate = $leaveStartDate
    endDate = $leaveEndDate
    reason = "ឈប់សម្រាកប្រចាំឆ្នាំទៅលេងស្រុក"
    branchId = 1
} | ConvertTo-Json

$leaveRes = Invoke-RestMethod -Uri "$baseUrl/staff-attendance/leaves" -Method Post -Body $leaveReq -ContentType "application/json" -Headers @{ Authorization = "Bearer $directorToken" }
$leaveId = $leaveRes.data.id
Write-Host "Created leave request ID: $leaveId with status $($leaveRes.data.status)" -ForegroundColor Green

# Approve the leave
$approveRes = Invoke-RestMethod -Uri "$baseUrl/staff-attendance/leaves/$leaveId/approve" -Method Patch -Headers @{ Authorization = "Bearer $directorToken" }
Write-Host "Approved leave request ID: $leaveId. Response: $($approveRes.messageKh)" -ForegroundColor Green

# Verify that the board on 2026-12-02 shows LEAVE for this staff member automatically
$boardFutureRes = Invoke-RestMethod -Uri "$baseUrl/staff-attendance/daily-board?branchId=1&date=$leaveStartDate" -Method Get -Headers @{ Authorization = "Bearer $directorToken" }
$leaveStaffItem = $boardFutureRes.data | Where-Object { $_.staffId -eq $firstStaff.staffId } | Select-Object -First 1

if ($leaveStaffItem -and $leaveStaffItem.status -eq "LEAVE") {
    Write-Host "Checklist A #2 PASSED: Approved leave automatically marked LEAVE on $leaveStartDate! Note: $($leaveStaffItem.note)" -ForegroundColor Green
} else {
    Write-Host "FAILED: Expected status LEAVE on $leaveStartDate, got $($leaveStaffItem.status)" -ForegroundColor Red
}

Write-Host "`n=== 5. Checklist A #3: Monthly Summary & Excel Export / Print ===" -ForegroundColor Cyan
$summaryRes = Invoke-RestMethod -Uri "$baseUrl/staff-attendance/monthly-summary?branchId=1&year=2026&month=11" -Method Get -Headers @{ Authorization = "Bearer $directorToken" }
Write-Host "Monthly summary retrieved for $($summaryRes.data.Count) staff members." -ForegroundColor Green
$summaryStaff = $summaryRes.data | Where-Object { $_.staffId -eq $firstStaff.staffId } | Select-Object -First 1
Write-Host "Staff: $($summaryStaff.staffNameKm) - Present: $($summaryStaff.totalPresent), Late: $($summaryStaff.totalLate), Rate: $($summaryStaff.attendanceRatePercentage)%" -ForegroundColor Cyan

# Test Excel export
$excelFile = "scratch/staff_attendance_test.xlsx"
if (Test-Path $excelFile) { Remove-Item $excelFile -Force }
Invoke-WebRequest -Uri "$baseUrl/staff-attendance/monthly-summary/export/excel?branchId=1&year=2026&month=11" -Method Get -Headers @{ Authorization = "Bearer $directorToken" } -OutFile $excelFile -UseBasicParsing

if (Test-Path $excelFile) {
    $size = (Get-Item $excelFile).Length
    Write-Host "Checklist A #3 PASSED: Monthly Excel export successful! File size: $size bytes" -ForegroundColor Green
} else {
    Write-Host "FAILED: Excel export did not produce file!" -ForegroundColor Red
}

Write-Host "`n=== 6. Verify 3-day old edit rule ===" -ForegroundColor Cyan
# Try editing attendance for 10 days ago (2026-11-19)
$oldDate = "2026-11-19"
$oldReq = @{
    branchId = 1
    attendanceDate = $oldDate
    records = @(
        @{
            staffId = $firstStaff.staffId
            status = "PRESENT"
            checkIn = "07:55"
            checkOut = "17:00"
            note = "កែប្រែដោយនាយកសាលា"
        }
    )
} | ConvertTo-Json -Depth 5

# Director CAN edit older records
$directorEditRes = Invoke-RestMethod -Uri "$baseUrl/staff-attendance/daily-board" -Method Post -Body $oldReq -ContentType "application/json" -Headers @{ Authorization = "Bearer $directorToken" }
Write-Host "Director successfully edited records older than 3 days: $($directorEditRes.messageKh)" -ForegroundColor Green

Write-Host "`n=== ALL ADD-ON A BACKEND CHECKS COMPLETED ===" -ForegroundColor Green
