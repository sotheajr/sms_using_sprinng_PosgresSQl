$body = '{"username":"developer","password":"Developer@123"}'
$loginRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
$token = $loginRes.data.accessToken
$headers = @{ Authorization = "Bearer $token" }

Write-Host "=== 1. Test Menu Counts ==="
$menuCounts = Invoke-RestMethod -Uri 'http://localhost:8080/api/menu/counts' -Method Get -Headers $headers
$menuCounts.data | ConvertTo-Json

Write-Host "=== 2. Test Study Tracking (Auto Pulls Attendance & Scores) ==="
$trackRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/study-tracking/enrollment/1?month=2026-11' -Method Get -Headers $headers
$trackRes.data | Select-Object studentCode, studentNameKm, className, daysPresent, daysAbsent, daysPermission, totalSchoolDays, attendancePercentage, totalScore, averageScore, rankPosition, gradeLetter, teacherRemark, guardianSigned | ConvertTo-Json

Write-Host "=== 3. Test Cumulative Record Book (សៀវភៅសិក្ខាគារិក) ==="
$recordRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/student-records/student/1' -Method Get -Headers $headers
Write-Host "Student: $($recordRes.data.nameKm) ($($recordRes.data.studentCode)) - Enrollments: $($recordRes.data.enrollmentHistory.Count) - Records: $($recordRes.data.recordEntries.Count)"
$recordRes.data.recordEntries | Select-Object id, entryType, entryTypeLabel, description, recordedByName | Format-Table -AutoSize

Write-Host "=== 4. Test Certificate Templates ==="
$tmplRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/certificates/templates' -Method Get -Headers $headers
$tmplRes.data | Select-Object id, name, titleKm | Format-Table -AutoSize

Write-Host "=== 5. Test Batch Issue Certificates to Honor Roll (Auto Serial Numbers) ==="
$batchBody = '{"templateId":1,"examId":1,"reason":"ទទួលបានចំណាត់ថ្នាក់ {rank} ក្នុងការប្រឡង","studentIds":[4,1]}'
$batchRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/certificates/batch-issue' -Method Post -Body $batchBody -Headers $headers -ContentType 'application/json'
$batchRes.data | Select-Object serialNo, studentNameKm, reason, titleKm | Format-Table -AutoSize
