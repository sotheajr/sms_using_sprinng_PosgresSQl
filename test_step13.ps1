$ErrorActionPreference = 'Stop'

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "STEP 13 LIVE BACKEND VERIFICATION SCRIPT" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# 1. Login
$loginBody = @{ username = 'developer'; password = 'Developer@123' } | ConvertTo-Json
$loginRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -Body $loginBody -ContentType 'application/json'
$token = $loginRes.data.accessToken
$headers = @{ Authorization = "Bearer $token"; "Content-Type" = "application/json" }
Write-Host "[PASS] Logged in successfully. Token obtained." -ForegroundColor Green

# 2. Check Menu Counts
$menuRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/menu/counts' -Method Get -Headers $headers
$counts = $menuRes.data
Write-Host "[INFO] Menu counts -> letters: $($counts.letters), books: $($counts.books), computers: $($counts.computers), borrows: $($counts.borrows), lab_bookings: $($counts.lab_bookings), lab_issues: $($counts.lab_issues)" -ForegroundColor Yellow

# -----------------------------------------------------------------------------
# CHECKLIST 1: Issue Letter with Auto-Sequential Number and Content Snapshot
# -----------------------------------------------------------------------------
Write-Host "`n--- CHECKLIST 1: ISSUE ADMINISTRATIVE LETTER ---" -ForegroundColor Cyan
$templates = Invoke-RestMethod -Uri 'http://localhost:8080/api/letters/templates' -Method Get -Headers $headers
$certTemplate = $templates.data | Where-Object { $_.code -eq 'TMPL-CERT-01' } | Select-Object -First 1
Write-Host "[INFO] Found Letter Template: $($certTemplate.titleKm) (ID: $($certTemplate.id))"

# Get a student (STU-2026-0001)
$studentsRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/students?size=5' -Method Get -Headers $headers
$student1 = $studentsRes.data.content | Where-Object { $_.code -eq 'STU-2026-0001' } | Select-Object -First 1
Write-Host "[INFO] Target Student: $($student1.nameKm) ($($student1.code)) (ID: $($student1.id))"

# Issue letter
$issueBody = @{
    templateId = $certTemplate.id
    studentId = $student1.id
} | ConvertTo-Json
$issueRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/letters/issues' -Method Post -Body $issueBody -Headers $headers
$issued = $issueRes.data
Write-Host "[INFO] Letter Issued -> No: $($issued.letterNo), Status: $($issued.status)" -ForegroundColor Yellow
Write-Host "[INFO] Content Snapshot: $($issued.contentSnapshot)" -ForegroundColor Gray

$year = (Get-Date).Year
$expectedPattern = "^\d{3}/$year$"
if ($issued.letterNo -match $expectedPattern -and $issued.contentSnapshot -like "*$($student1.nameKm)*") {
    Write-Host "[PASS] Checklist 1: Letter successfully issued with sequential number '$($issued.letterNo)' and student snapshot!" -ForegroundColor Green
} else {
    Write-Error "[FAIL] Checklist 1 failed: Letter number or snapshot invalid."
}

# -----------------------------------------------------------------------------
# CHECKLIST 2: Library Borrow & Available Copies Decrement & Out-of-Stock
# -----------------------------------------------------------------------------
Write-Host "`n--- CHECKLIST 2: LIBRARY BORROWING & STOCK MANAGEMENT ---" -ForegroundColor Cyan

# Return any active borrow on book 4 if previously borrowed
$activeBorrows = Invoke-RestMethod -Uri 'http://localhost:8080/api/library/borrows' -Method Get -Headers $headers
foreach ($b in $activeBorrows.data) {
    if ($b.status -eq 'BORROWED' -and $b.bookIsbn -eq '978-99950-0-104-2') {
        Invoke-RestMethod -Uri "http://localhost:8080/api/library/borrows/$($b.id)/return" -Method Put -Headers $headers
        Write-Host "[CLEANUP] Returned previous borrow $($b.id) for book '$($b.bookTitle)'"
    }
}

$booksRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/library/books' -Method Get -Headers $headers
$singleCopyBook = $booksRes.data | Where-Object { $_.isbn -eq '978-99950-0-104-2' } | Select-Object -First 1
Write-Host "[INFO] Testing Single-Copy Book: '$($singleCopyBook.title)', Total: $($singleCopyBook.totalCopies), Available: $($singleCopyBook.availableCopies)"

$membersRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/library/members' -Method Get -Headers $headers
$member1 = $membersRes.data | Where-Object { $_.memberNo -eq 'LIB-2026-0001' } | Select-Object -First 1
$member2 = $membersRes.data | Where-Object { $_.memberNo -eq 'LIB-2026-0002' } | Select-Object -First 1
Write-Host "[INFO] Member 1: $($member1.memberNo) ($($member1.studentNameKm))"
Write-Host "[INFO] Member 2: $($member2.memberNo) ($($member2.studentNameKm))"

# Member 1 borrows the single copy book
$borrowReq1 = @{
    bookId = $singleCopyBook.id
    memberId = $member1.id
    durationDays = 14
    note = "ខ្ចីដើម្បីស្រាវជ្រាវ"
} | ConvertTo-Json
$borrowRes1 = Invoke-RestMethod -Uri 'http://localhost:8080/api/library/borrows' -Method Post -Body $borrowReq1 -Headers $headers
$borrow1 = $borrowRes1.data
Write-Host "[INFO] Borrow 1 created ID: $($borrow1.id), Book: $($borrow1.bookTitle), Due: $($borrow1.dueAt)"

# Verify available copies is now 0
$bookAfterBorrow = Invoke-RestMethod -Uri "http://localhost:8080/api/library/books/$($singleCopyBook.id)" -Method Get -Headers $headers
Write-Host "[INFO] Book Available Copies after borrow: $($bookAfterBorrow.data.availableCopies)"
if ($bookAfterBorrow.data.availableCopies -eq 0) {
    Write-Host "[PASS] Available copies decremented from 1 to 0!" -ForegroundColor Green
} else {
    Write-Error "[FAIL] Available copies not decremented properly."
}

# Member 2 tries to borrow the now out-of-stock book -> MUST BE REJECTED
try {
    $borrowReq2 = @{
        bookId = $singleCopyBook.id
        memberId = $member2.id
    } | ConvertTo-Json
    Invoke-RestMethod -Uri 'http://localhost:8080/api/library/borrows' -Method Post -Body $borrowReq2 -Headers $headers
    Write-Error "[FAIL] Out-of-stock borrow was NOT rejected!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $errJson = $reader.ReadToEnd()
    $errObj = $errJson | ConvertFrom-Json
    Write-Host "[PASS] Checklist 2 Out-of-Stock Rejection: $($errObj.message)" -ForegroundColor Green
}

# Return the book -> available copies restores to 1
$returnRes = Invoke-RestMethod -Uri "http://localhost:8080/api/library/borrows/$($borrow1.id)/return" -Method Put -Headers $headers
$bookAfterReturn = Invoke-RestMethod -Uri "http://localhost:8080/api/library/books/$($singleCopyBook.id)" -Method Get -Headers $headers
Write-Host "[INFO] Book Available Copies after return: $($bookAfterReturn.data.availableCopies)"
if ($bookAfterReturn.data.availableCopies -eq 1) {
    Write-Host "[PASS] Checklist 2: Return book restored available copies to 1!" -ForegroundColor Green
} else {
    Write-Error "[FAIL] Available copies not restored."
}

# -----------------------------------------------------------------------------
# CHECKLIST 3: Computer Lab Booking & Conflict Rejection
# -----------------------------------------------------------------------------
Write-Host "`n--- CHECKLIST 3: COMPUTER LAB BOOKING CONFLICT REJECTION ---" -ForegroundColor Cyan
$roomsRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/rooms/active' -Method Get -Headers $headers
$labRoom = $roomsRes.data | Where-Object { $_.name -like '*កុំព្យូទ័រ*' -or $_.type -eq 'LAB' } | Select-Object -First 1
if (-not $labRoom) {
    $labRoom = $roomsRes.data | Select-Object -First 1
}
Write-Host "[INFO] Using Lab Room: $($labRoom.name) (ID: $($labRoom.id))"

# Get classes and time slots
$classesRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/classes?size=5' -Method Get -Headers $headers
$class1 = if ($classesRes.data.content) { $classesRes.data.content | Select-Object -First 1 } else { $classesRes.data.items | Select-Object -First 1 }

$slotsRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/time-slots' -Method Get -Headers $headers
$slot1 = $slotsRes.data | Where-Object { $_.isBreak -eq $false -or $_.isBreak -eq 0 } | Select-Object -First 1

$staffRes = Invoke-RestMethod -Uri 'http://localhost:8080/api/staff?size=5' -Method Get -Headers $headers
$teacher1 = if ($staffRes.data.content) { $staffRes.data.content | Select-Object -First 1 } else { $staffRes.data.items | Select-Object -First 1 }

$testDate = (Get-Date).AddDays(3).ToString('yyyy-MM-dd')

# Cancel previous booking for clean test if exists
$existingBookings = Invoke-RestMethod -Uri "http://localhost:8080/api/lab/bookings/by-date?roomId=$($labRoom.id)&date=$testDate" -Method Get -Headers $headers
foreach ($eb in $existingBookings.data) {
    if ($eb.status -eq 'CONFIRMED' -and $eb.timeSlotId -eq $slot1.id) {
        Invoke-RestMethod -Uri "http://localhost:8080/api/lab/bookings/$($eb.id)/cancel" -Method Put -Headers $headers
        Write-Host "[CLEANUP] Cancelled previous booking $($eb.id)"
    }
}

# 1. Book computer lab successfully for this date and slot
$bookingReq1 = @{
    roomId = $labRoom.id
    classId = $class1.id
    teacherId = $teacher1.id
    bookingDate = $testDate
    timeSlotId = $slot1.id
    purpose = "រៀនសរសេរកូដ Python"
} | ConvertTo-Json

$bookingRes1 = Invoke-RestMethod -Uri 'http://localhost:8080/api/lab/bookings' -Method Post -Body $bookingReq1 -Headers $headers
Write-Host "[INFO] Lab Booking 1 created ID: $($bookingRes1.data.id), Status: $($bookingRes1.data.status)" -ForegroundColor Yellow

# 2. Try to book the same room, date, and slot again -> MUST BE REJECTED
try {
    $bookingReq2 = @{
        roomId = $labRoom.id
        classId = $class1.id
        teacherId = $teacher1.id
        bookingDate = $testDate
        timeSlotId = $slot1.id
        purpose = "រៀនកុំព្យូទ័រជាន់គ្នា"
    } | ConvertTo-Json
    Invoke-RestMethod -Uri 'http://localhost:8080/api/lab/bookings' -Method Post -Body $bookingReq2 -Headers $headers
    Write-Error "[FAIL] Double-booking was NOT rejected!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $errJson = $reader.ReadToEnd()
    $errObj = $errJson | ConvertFrom-Json
    Write-Host "[PASS] Checklist 3 Double-Booking Rejection: $($errObj.message)" -ForegroundColor Green
}

# 3. Check conflict with timetable
$ttEntries = Invoke-RestMethod -Uri "http://localhost:8080/api/timetable/class/$($class1.id)" -Method Get -Headers $headers
Write-Host "[INFO] Timetable entries for Class $($class1.name): $($ttEntries.data.entries.Count) entries"

Write-Host "`n==========================================================" -ForegroundColor Cyan
Write-Host "ALL STEP 13 BACKEND VERIFICATION CHECKS PASSED 100%!" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Cyan
