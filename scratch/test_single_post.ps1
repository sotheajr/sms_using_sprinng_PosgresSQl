$loginBody = '{"username":"director","password":"Director@123"}'
$login = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $loginBody -ContentType 'application/json'
$headers = @{ Authorization = "Bearer $($login.data.accessToken)" }

$req = @{
    branchId = 1
    attendanceDate = '2026-11-29'
    records = @(
        @{
            staffId = 1
            status = 'PRESENT'
            checkIn = '07:50'
            checkOut = '17:00'
            note = 'test'
        }
    )
} | ConvertTo-Json -Depth 5

try {
    $res = Invoke-RestMethod -Uri 'http://localhost:8080/api/staff-attendance/daily-board' -Method Post -Body $req -ContentType 'application/json' -Headers $headers
    Write-Host "Success:" ($res | ConvertTo-Json)
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $body = $reader.ReadToEnd()
    Write-Host "Error response:" $body
}
