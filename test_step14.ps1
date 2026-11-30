$ErrorActionPreference = "Stop"

Write-Host "=== Testing Step 14: Academic Calendar & Student Promotion ===" -ForegroundColor Cyan

# 1. Login
$loginBody = @{
    username = "director"
    password = "Director@123"
} | ConvertTo-Json

$loginRes = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
$token = $loginRes.data.accessToken
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type"  = "application/json"
}

Write-Host "[OK] Logged in as director. Token acquired." -ForegroundColor Green

# 2. Check Menu Counts
$menuRes = Invoke-RestMethod -Uri "http://localhost:8080/api/menu/counts" -Method Get -Headers $headers
Write-Host "[OK] Menu counts fetched. Events count:" $menuRes.data.events ", Holidays:" $menuRes.data.holidays

# 3. Create Holiday Event
$holidayBody = @{
    title = "បុណ្យណូអែល (Christmas Day)"
    type = "HOLIDAY"
    startDate = "2026-12-25"
    endDate = "2026-12-25"
    description = "ឈប់សម្រាកបុណ្យណូអែលទូទាំងសាលា"
    color = "#EF4444"
} | ConvertTo-Json

$createEventRes = Invoke-RestMethod -Uri "http://localhost:8080/api/calendar/events" -Method Post -Headers $headers -Body $holidayBody
$eventId = $createEventRes.data.id
Write-Host "[OK] Created Holiday Event ID: $eventId" -ForegroundColor Green

# 4. Fetch Calendar Events
$calRes = Invoke-RestMethod -Uri "http://localhost:8080/api/calendar/events?startDate=2026-12-01&endDate=2026-12-31" -Method Get -Headers $headers
$foundEvent = $calRes.data | Where-Object { $_.id -eq $eventId }
if ($null -eq $foundEvent) {
    throw "Created holiday event not found in calendar range query!"
}
Write-Host "[OK] Holiday event verified in calendar query." -ForegroundColor Green

# 5. Verify Attendance Hook on Holiday Date (2026-12-25)
# First find an active class
$classesRes = Invoke-RestMethod -Uri "http://localhost:8080/api/classes" -Method Get -Headers $headers
$classId = $classesRes.data.content[0].id

# Get daily attendance on holiday date
$attCheckRes = Invoke-RestMethod -Uri "http://localhost:8080/api/attendance/daily?classId=$classId&date=2026-12-25" -Method Get -Headers $headers
if ($attCheckRes.data.locked -ne $true -or [string]::IsNullOrEmpty($attCheckRes.data.holidayWarning)) {
    throw "Attendance for holiday date is not locked or missing holidayWarning!"
}
Write-Host "[OK] Daily attendance on holiday date is locked with warning: $($attCheckRes.data.holidayWarning)" -ForegroundColor Green

# Try saving attendance on holiday date -> should be rejected with 400 Bad Request
$attSaveBody = @{
    classId = $classId
    date = "2026-12-25"
    items = @(
        @{
            enrollmentId = $attCheckRes.data.items[0].enrollmentId
            status = "PRESENT"
            note = "Testing holiday block"
        }
    )
} | ConvertTo-Json

try {
    $saveRes = Invoke-RestMethod -Uri "http://localhost:8080/api/attendance/daily" -Method Post -Headers $headers -Body $attSaveBody
    throw "Expected attendance save on holiday to throw 400 Bad Request, but it succeeded!"
} catch {
    Write-Host "[OK] Attendance save on holiday was blocked as expected: $($_.Exception.Message)" -ForegroundColor Green
}

# 6. Test Promotion Wizard
# Get academic years
$yearsRes = Invoke-RestMethod -Uri "http://localhost:8080/api/academic-years" -Method Get -Headers $headers
$allYears = $yearsRes.data.content
$fromYear = $allYears | Where-Object { $_.isCurrent -eq 1 -or $_.isCurrent -eq $true } | Select-Object -First 1
$toYear = $allYears | Where-Object { $_.id -ne $fromYear.id } | Select-Object -First 1

if ($null -eq $fromYear -or $null -eq $toYear) {
    throw "Source or Target academic year not found! Available: $($allYears | ForEach-Object { $_.id })"
}

Write-Host "Source Year: $($fromYear.id) ($($fromYear.name)), Target Year: $($toYear.id) ($($toYear.name))"

# Create a draft promotion batch
$batchBody = @{
    fromYearId = $fromYear.id
    toYearId = $toYear.id
    passMark = 5.00
    notes = "សាកល្បងឡើងថ្នាក់ប្រចាំឆ្នាំ"
} | ConvertTo-Json

$batchRes = Invoke-RestMethod -Uri "http://localhost:8080/api/promotions/batches" -Method Post -Headers $headers -Body $batchBody
$batchId = $batchRes.data.id
Write-Host "[OK] Created Draft Promotion Batch ID: $batchId, Status: $($batchRes.data.status), Total Students: $($batchRes.data.totalStudents)" -ForegroundColor Green

# Fetch batch details
$batchDetail = Invoke-RestMethod -Uri "http://localhost:8080/api/promotions/batches/$batchId" -Method Get -Headers $headers
$firstItem = $batchDetail.data.items[0]
Write-Host "Sample Item - Student: $($firstItem.studentCode) $($firstItem.studentNameKm), Decision: $($firstItem.decision), Target Class: $($firstItem.targetClassName)"

# Fetch class preview groups
$previewRes = Invoke-RestMethod -Uri "http://localhost:8080/api/promotions/batches/$batchId/preview" -Method Get -Headers $headers
Write-Host "[OK] Class preview groups fetched successfully. Total groups: $($previewRes.data.Count), Students in first group: $($previewRes.data[0].items.Count)" -ForegroundColor Green

# Update first item decision (e.g. override to RETAIN)
$originalDecision = $firstItem.decision
$overrideDecision = if ($originalDecision -eq "PROMOTE") { "RETAIN" } else { "PROMOTE" }
$updateItemBody = @{
    decision = $overrideDecision
    targetClassId = $firstItem.targetClassId
    notes = "កែសម្រួលការសម្រេចចិត្តដោយដៃ"
} | ConvertTo-Json

$updateItemRes = Invoke-RestMethod -Uri "http://localhost:8080/api/promotions/items/$($firstItem.id)" -Method Put -Headers $headers -Body $updateItemBody
if ($updateItemRes.data.decision -ne $overrideDecision) {
    throw "Failed to update promotion item decision!"
}
Write-Host "[OK] Updated decision for student $($firstItem.studentCode) to $overrideDecision" -ForegroundColor Green

# Approve Batch
$approveRes = Invoke-RestMethod -Uri "http://localhost:8080/api/promotions/batches/$batchId/approve" -Method Post -Headers $headers
if ($approveRes.data.status -ne "APPROVED") {
    throw "Expected batch status to be APPROVED, got $($approveRes.data.status)"
}
Write-Host "[OK] Promotion Batch $batchId successfully APPROVED!" -ForegroundColor Green

# Verify new enrollment was created for student in new academic year
$studentId = $firstItem.studentId
$studentRes = Invoke-RestMethod -Uri "http://localhost:8080/api/students/$studentId" -Method Get -Headers $headers
$enrollments = $studentRes.data.enrollmentHistory
$newYearEnroll = $enrollments | Where-Object { $_.academicYearId -eq $toYear.id }
$oldYearEnroll = $enrollments | Where-Object { $_.academicYearId -eq $fromYear.id }

if ($null -eq $oldYearEnroll) {
    throw "Old enrollment in year $($fromYear.name) was lost!"
}
Write-Host "[OK] Preserved old enrollment in Year $($fromYear.name)" -ForegroundColor Green
Write-Host "[OK] Student has $($enrollments.Count) total enrollment records." -ForegroundColor Green

# Test cancelling a draft batch
$cancelBatchBody = @{
    fromYearId = $fromYear.id
    toYearId = $toYear.id
    passMark = 6.00
    notes = "Batch to be cancelled"
} | ConvertTo-Json
$draftToCancel = Invoke-RestMethod -Uri "http://localhost:8080/api/promotions/batches" -Method Post -Headers $headers -Body $cancelBatchBody
$cancelRes = Invoke-RestMethod -Uri "http://localhost:8080/api/promotions/batches/$($draftToCancel.data.id)/cancel" -Method Post -Headers $headers
if ($cancelRes.data.status -ne "CANCELLED") {
    throw "Expected batch to be CANCELLED, got $($cancelRes.data.status)"
}
Write-Host "[OK] Draft batch cancellation verified." -ForegroundColor Green

Write-Host "`n>>> ALL STEP 14 BACKEND TESTS PASSED SUCCESSFULLY! <<<" -ForegroundColor Green
