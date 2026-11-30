$src = 'C:\Users\USER\.gemini\antigravity\brain\0e75095f-b55a-406c-80b7-4fb5b9f0200e\browser_sandbox\screenshots'
$destWorkspace = 'd:\My Project\SMS\browser_evidence\step13'
$destArtifact = 'C:\Users\USER\.gemini\antigravity\brain\a8fd96bf-3b48-4169-879c-0bbc22cb88c1\browser_evidence\step13'

New-Item -ItemType Directory -Force -Path $destWorkspace | Out-Null
New-Item -ItemType Directory -Force -Path $destArtifact | Out-Null

$mapping = @{
    'step_14_shot_1_step13_01_letter_print_preview.png' = 'step13_01_letter_print_preview.png'
    'step_17_shot_1_step13_02_letter_issue_form.png' = 'step13_02_letter_issue_form.png'
    'step_17_shot_2_step13_03_letter_templates.png' = 'step13_03_letter_templates.png'
    'step_22_shot_1_step13_04_library_books.png' = 'step13_04_library_books.png'
    'step_22_shot_2_step13_05_borrow_modal.png' = 'step13_05_borrow_modal.png'
    'step_40_shot_1_step13_06_library_borrows.png' = 'step13_06_library_borrows.png'
    'step_33_shot_3_step13_07_lab_computer_grid.png' = 'step13_07_lab_computer_grid.png'
    'step_26_shot_2_step13_08_lab_booking_modal.png' = 'step13_08_lab_booking_modal.png'
    'step_33_shot_2_step13_09_lab_bookings_table.png' = 'step13_09_lab_bookings_table.png'
    'step_33_shot_1_step13_10_lab_issues.png' = 'step13_10_lab_issues.png'
}

foreach ($entry in $mapping.GetEnumerator()) {
    $srcFile = Join-Path $src $entry.Key
    if (Test-Path $srcFile) {
        Copy-Item -Path $srcFile -Destination (Join-Path $destWorkspace $entry.Value) -Force
        Copy-Item -Path $srcFile -Destination (Join-Path $destArtifact $entry.Value) -Force
        Write-Host ('Copied ' + $entry.Value) -ForegroundColor Green
    } else {
        Write-Host ('Missing: ' + $srcFile) -ForegroundColor Red
    }
}
Get-ChildItem -Path $destWorkspace
