package com.school.staff.attendance;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * សេវាកម្មសម្រាប់ Export របាយការណ៍សង្ខេបវត្តមានបុគ្គលិកប្រចាំខែជា Excel
 */
@Service
public class StaffAttendanceExcelService {

    public byte[] exportMonthlyAttendanceToExcel(List<StaffAttendanceMonthlySummaryDto> summaries, int year, int month, String branchName) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("វត្តមានបុគ្គលិក");

            // Title Row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(String.format("របាយការណ៍វត្តមានបុគ្គលិកប្រចាំខែ %02d/%d - សាខា៖ %s", month, year, branchName != null ? branchName : "ទូទៅ"));
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());
            titleStyle.setFont(titleFont);
            titleCell.setCellStyle(titleStyle);

            // Header Style
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Columns definition
            LocalDate start = LocalDate.of(year, month, 1);
            int daysInMonth = start.lengthOfMonth();

            String[] baseColumns = {
                    "ល.រ", "កូដ", "ឈ្មោះខ្មែរ", "ឈ្មោះឡាតាំង", "មុខតំណែង", "ដេប៉ាតឺម៉ង់"
            };

            Row headerRow = sheet.createRow(2);
            headerRow.setHeightInPoints(24);

            int colIdx = 0;
            for (String col : baseColumns) {
                Cell cell = headerRow.createCell(colIdx++);
                cell.setCellValue(col);
                cell.setCellStyle(headerStyle);
            }

            // Days of the month columns (1 .. daysInMonth)
            for (int d = 1; d <= daysInMonth; d++) {
                Cell cell = headerRow.createCell(colIdx++);
                cell.setCellValue(String.format("%02d", d));
                cell.setCellStyle(headerStyle);
            }

            // Summary columns
            String[] summaryColumns = {
                    "វត្តមាន (P)", "យឺត (L)", "អវត្តមាន (A)", "ច្បាប់ (LV)", "បេសកកម្ម (M)", "សរុបថ្ងៃ", "ភាគរយ (%)"
            };
            for (String col : summaryColumns) {
                Cell cell = headerRow.createCell(colIdx++);
                cell.setCellValue(col);
                cell.setCellStyle(headerStyle);
            }

            // Data Style
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle centerStyle = workbook.createCellStyle();
            centerStyle.cloneStyleFrom(dataStyle);
            centerStyle.setAlignment(HorizontalAlignment.CENTER);

            int rowIdx = 3;
            int seq = 1;

            for (StaffAttendanceMonthlySummaryDto s : summaries) {
                Row row = sheet.createRow(rowIdx++);
                row.setHeightInPoints(20);

                int c = 0;
                // Base
                Cell c0 = row.createCell(c++);
                c0.setCellValue(seq++);
                c0.setCellStyle(centerStyle);

                Cell c1 = row.createCell(c++);
                c1.setCellValue(s.getStaffCode() != null ? s.getStaffCode() : "-");
                c1.setCellStyle(centerStyle);

                Cell c2 = row.createCell(c++);
                c2.setCellValue(s.getStaffNameKm() != null ? s.getStaffNameKm() : "-");
                c2.setCellStyle(dataStyle);

                Cell c3 = row.createCell(c++);
                c3.setCellValue(s.getStaffNameEn() != null ? s.getStaffNameEn() : "-");
                c3.setCellStyle(dataStyle);

                Cell c4 = row.createCell(c++);
                c4.setCellValue(s.getPosition() != null ? s.getPosition() : "-");
                c4.setCellStyle(dataStyle);

                Cell c5 = row.createCell(c++);
                c5.setCellValue(s.getDepartment() != null ? s.getDepartment() : "-");
                c5.setCellStyle(dataStyle);

                // Days status
                for (int d = 1; d <= daysInMonth; d++) {
                    String dateKey = String.format("%04d-%02d-%02d", year, month, d);
                    String st = s.getDailyStatus().get(dateKey);
                    String shortStatus = "-";
                    if ("PRESENT".equalsIgnoreCase(st)) shortStatus = "P";
                    else if ("LATE".equalsIgnoreCase(st)) shortStatus = "L";
                    else if ("ABSENT".equalsIgnoreCase(st)) shortStatus = "A";
                    else if ("LEAVE".equalsIgnoreCase(st)) shortStatus = "LV";
                    else if ("MISSION".equalsIgnoreCase(st)) shortStatus = "M";

                    Cell cd = row.createCell(c++);
                    cd.setCellValue(shortStatus);
                    cd.setCellStyle(centerStyle);
                }

                // Summary
                Cell cp = row.createCell(c++);
                cp.setCellValue(s.getTotalPresent());
                cp.setCellStyle(centerStyle);

                Cell cl = row.createCell(c++);
                cl.setCellValue(s.getTotalLate());
                cl.setCellStyle(centerStyle);

                Cell ca = row.createCell(c++);
                ca.setCellValue(s.getTotalAbsent());
                ca.setCellStyle(centerStyle);

                Cell clv = row.createCell(c++);
                clv.setCellValue(s.getTotalLeave());
                clv.setCellStyle(centerStyle);

                Cell cm = row.createCell(c++);
                cm.setCellValue(s.getTotalMission());
                cm.setCellStyle(centerStyle);

                Cell ctot = row.createCell(c++);
                ctot.setCellValue(s.getTotalRecordedDays());
                ctot.setCellStyle(centerStyle);

                Cell crate = row.createCell(c++);
                crate.setCellValue(String.format("%.1f%%", s.getAttendanceRatePercentage()));
                crate.setCellStyle(centerStyle);
            }

            // Pre-calculate fixed widths
            sheet.setColumnWidth(0, 2000);  // No.
            sheet.setColumnWidth(1, 3500);  // Code
            sheet.setColumnWidth(2, 6000);  // Name Km
            sheet.setColumnWidth(3, 6000);  // Name En
            sheet.setColumnWidth(4, 5000);  // Position
            sheet.setColumnWidth(5, 5000);  // Department

            for (int d = 0; d < daysInMonth; d++) {
                sheet.setColumnWidth(6 + d, 1400); // 1..31 days
            }

            int endCol = 6 + daysInMonth;
            for (int sIdx = 0; sIdx < 7; sIdx++) {
                sheet.setColumnWidth(endCol + sIdx, 3000);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("បរាជ័យក្នុងការទាញយកឯកសារ Excel: " + e.getMessage(), e);
        }
    }
}
