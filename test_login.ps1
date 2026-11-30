$body = '{"username":"director","password":"Director@123"}'
$loginRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $body -ContentType 'application/json'
$headers = @{ Authorization = "Bearer $($loginRes.data.accessToken)" }
$actRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/users/1/status' -Method Patch -Headers $headers
Write-Host "Status Result: $($actRes.messageKh) - User: $($actRes.data.username) - isActive: $($actRes.data.isActive)"

# Verify developer login works
$devBody = '{"username":"developer","password":"Developer@123"}'
$devLogin = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $devBody -ContentType 'application/json'
Write-Host "Developer Login: $($devLogin.messageKh) - Token: $($devLogin.data.accessToken.Substring(0, 20))..."
