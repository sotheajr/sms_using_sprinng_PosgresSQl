# Test ADD-ON B: Audit Logs backend verification
$baseUrl = "http://localhost:8080/api"

Write-Host "=== 1. Login as DEVELOPER ===" -ForegroundColor Cyan
$devLoginBody = @{
    username = "developer"
    password = "Developer@123"
} | ConvertTo-Json

$devLoginRes = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $devLoginBody -ContentType "application/json"
$devToken = $devLoginRes.data.accessToken
Write-Host "Developer logged in successfully. User ID: $($devLoginRes.data.user.id)" -ForegroundColor Green

Write-Host "`n=== 2. Login as TEACHER ===" -ForegroundColor Cyan
$teacherLoginBody = @{
    username = "teacher.chenda"
    password = "Teacher@123"
} | ConvertTo-Json

$teacherLoginRes = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $teacherLoginBody -ContentType "application/json"
$teacherToken = $teacherLoginRes.data.accessToken
Write-Host "Teacher logged in successfully." -ForegroundColor Green

Write-Host "`n=== 3. Verify Checklist #3: TEACHER calls /api/audit-logs -> 403 ===" -ForegroundColor Cyan
try {
    $res = Invoke-RestMethod -Uri "$baseUrl/audit-logs" -Method Get -Headers @{ Authorization = "Bearer $teacherToken" }
    Write-Host "FAILED: Teacher got 200 instead of 403!" -ForegroundColor Red
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    Write-Host "SUCCESS: Teacher was blocked with HTTP Status: $statusCode" -ForegroundColor Green
    if ($statusCode -eq 403) {
        Write-Host "Checklist #3 PASSED: TEACHER gets 403 Forbidden on /api/audit-logs!" -ForegroundColor Green
    } else {
        Write-Host "Expected 403, got $statusCode" -ForegroundColor Yellow
    }
}

Write-Host "`n=== 4. Verify Checklist #2: Failed login is recorded as LOGIN_FAILED ===" -ForegroundColor Cyan
$invalidLoginBody = @{
    username = "nonexistent_user_test"
    password = "WrongPassword999!"
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $invalidLoginBody -ContentType "application/json"
} catch {
    Write-Host "Received expected error on invalid login: $($_.Exception.Message)" -ForegroundColor Yellow
}

# Now inspect audit logs as DEVELOPER
$logsRes = Invoke-RestMethod -Uri "$baseUrl/audit-logs?action=LOGIN_FAILED" -Method Get -Headers @{ Authorization = "Bearer $devToken" }
$failedLog = $logsRes.data.content | Where-Object { $_.username -eq "nonexistent_user_test" } | Select-Object -First 1

if ($failedLog) {
    Write-Host "Checklist #2 PASSED: LOGIN_FAILED recorded! Log ID: $($failedLog.id), Action: $($failedLog.action), Username: $($failedLog.username)" -ForegroundColor Green
    Write-Host "New Value JSON: $($failedLog.newValue)" -ForegroundColor Gray
} else {
    Write-Host "FAILED: Could not find LOGIN_FAILED audit log for nonexistent_user_test!" -ForegroundColor Red
}

Write-Host "`n=== 5. Verify Checklist #1: Create and Edit user -> audit row with old and new values ===" -ForegroundColor Cyan
$uniqueUsername = "audit_test_" + (Get-Random -Minimum 1000 -Maximum 9999)
$createUserBody = @{
    username = $uniqueUsername
    password = "Password@123"
    fullNameKh = "សាកល្បង សវនកម្ម"
    fullNameEn = "Audit Test User"
    email = "$uniqueUsername@school.com"
    phoneNumber = "012345678"
    roleCodes = @("TEACHER")
    branchId = 1
} | ConvertTo-Json

$createRes = Invoke-RestMethod -Uri "$baseUrl/users" -Method Post -Body $createUserBody -ContentType "application/json" -Headers @{ Authorization = "Bearer $devToken" }
$newUserId = $createRes.data.id
Write-Host "Created user: $uniqueUsername with ID: $newUserId" -ForegroundColor Green

# Update the user
$updateUserBody = @{
    fullNameKh = "សាកល្បង សវនកម្ម កែប្រែ"
    fullNameEn = "Audit Test User Updated"
    email = "$uniqueUsername.updated@school.com"
    phoneNumber = "098765432"
    roleCodes = @("TEACHER")
    branchId = 1
} | ConvertTo-Json

$updateRes = Invoke-RestMethod -Uri "$baseUrl/users/$newUserId" -Method Put -Body $updateUserBody -ContentType "application/json" -Headers @{ Authorization = "Bearer $devToken" }
Write-Host "Updated user ID: $newUserId" -ForegroundColor Green

# Query audit logs for SYS_USER and this user ID
$userAuditLogs = Invoke-RestMethod -Uri "$baseUrl/audit-logs?table=SYS_USER&search=$uniqueUsername" -Method Get -Headers @{ Authorization = "Bearer $devToken" }

Write-Host "Found $($userAuditLogs.data.content.Count) audit log entries for user $uniqueUsername" -ForegroundColor Cyan

$createLog = $userAuditLogs.data.content | Where-Object { $_.action -eq "CREATE" } | Select-Object -First 1
$updateLog = $userAuditLogs.data.content | Where-Object { $_.action -eq "UPDATE" } | Select-Object -First 1

if ($createLog) {
    Write-Host "CREATE audit row found: ID=$($createLog.id), Action=$($createLog.action)" -ForegroundColor Green
    Write-Host "  New Value: $($createLog.newValue)" -ForegroundColor Gray
} else {
    Write-Host "CREATE audit row not found!" -ForegroundColor Red
}

if ($updateLog) {
    Write-Host "UPDATE audit row found: ID=$($updateLog.id), Action=$($updateLog.action)" -ForegroundColor Green
    Write-Host "  Old Value: $($updateLog.oldValue)" -ForegroundColor Gray
    Write-Host "  New Value: $($updateLog.newValue)" -ForegroundColor Gray
    if ($updateLog.oldValue -and $updateLog.newValue) {
        Write-Host "Checklist #1 PASSED: CREATE and UPDATE both audited with Old & New JSON values!" -ForegroundColor Green
    } else {
        Write-Host "Warning: Old or New value was empty!" -ForegroundColor Yellow
    }
} else {
    Write-Host "UPDATE audit row not found!" -ForegroundColor Red
}

Write-Host "`n=== 6. Verify GET /api/menu/counts contains audit_logs ===" -ForegroundColor Cyan
$menuCountsRes = Invoke-RestMethod -Uri "$baseUrl/menu/counts" -Method Get -Headers @{ Authorization = "Bearer $devToken" }
Write-Host "audit_logs count from /api/menu/counts: $($menuCountsRes.data.audit_logs)" -ForegroundColor Green

Write-Host "`n=== 7. Verify Excel Export ===" -ForegroundColor Cyan
$excelOutFile = "scratch/test_audit.xlsx"
if (Test-Path $excelOutFile) { Remove-Item $excelOutFile -Force }
Invoke-WebRequest -Uri "$baseUrl/audit-logs/export/excel" -Method Get -Headers @{ Authorization = "Bearer $devToken" } -OutFile $excelOutFile -UseBasicParsing

if (Test-Path $excelOutFile) {
    $fileSize = (Get-Item $excelOutFile).Length
    Write-Host "Excel export SUCCESS! Generated file size: $fileSize bytes" -ForegroundColor Green
} else {
    Write-Host "Excel export FAILED: file not created" -ForegroundColor Red
}

Write-Host "`n=== ALL BACKEND CHECKS COMPLETED ===" -ForegroundColor Green
