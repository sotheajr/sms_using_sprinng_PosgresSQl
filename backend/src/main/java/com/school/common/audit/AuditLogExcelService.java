package com.school.common.audit;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * សេវាកម្មសម្រាប់ Export កំណត់ត្រាសវនកម្មជា Excel
 */
@Service
public class AuditLogExcelService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public byte[] exportAuditLogsToExcel(List<AuditLogResponseDto> logs) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("កំណត់ត្រាសវនកម្ម (Audit Logs)");

            // Title Row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("របាយការណ៍កំណត់ត្រាសវនកម្មប្រព័ន្ធ (Audit Logs Report)");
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

            String[] columns = {
                    "ល.រ",
                    "កាលបរិច្ឆេទ & ម៉ោង",
                    "អ្នកប្រើប្រាស់",
                    "លេខសម្គាល់អ្នកប្រើ",
                    "សកម្មភាព (Action)",
                    "តារាង/អង្គភាព",
                    "លេខកត់ត្រា",
                    "ព័ត៌មានពិពណ៌នា",
                    "អាសយដ្ឋាន IP",
                    "កម្មវិធីរុករក (User Agent)"
            };

            Row headerRow = sheet.createRow(2);
            headerRow.setHeightInPoints(24);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Cell Data Style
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
            for (AuditLogResponseDto log : logs) {
                Row row = sheet.createRow(rowIdx++);
                row.setHeightInPoints(20);

                // 0: Sequence
                Cell c0 = row.createCell(0);
                c0.setCellValue(seq++);
                c0.setCellStyle(centerStyle);

                // 1: Created At
                Cell c1 = row.createCell(1);
                c1.setCellValue(log.getCreatedAt() != null ? log.getCreatedAt().format(DATE_TIME_FORMATTER) : "-");
                c1.setCellStyle(centerStyle);

                // 2: Username
                Cell c2 = row.createCell(2);
                c2.setCellValue(log.getUsername() != null ? log.getUsername() : "-");
                c2.setCellStyle(dataStyle);

                // 3: User ID
                Cell c3 = row.createCell(3);
                c3.setCellValue(log.getUserId() != null ? String.valueOf(log.getUserId()) : "-");
                c3.setCellStyle(centerStyle);

                // 4: Action
                Cell c4 = row.createCell(4);
                c4.setCellValue(log.getAction() != null ? log.getAction() : "-");
                c4.setCellStyle(centerStyle);

                // 5: Entity Table
                Cell c5 = row.createCell(5);
                c5.setCellValue(log.getEntityTable() != null ? log.getEntityTable() : "-");
                c5.setCellStyle(centerStyle);

                // 6: Entity ID
                Cell c6 = row.createCell(6);
                c6.setCellValue(log.getEntityId() != null ? log.getEntityId() : "-");
                c6.setCellStyle(centerStyle);

                // 7: Action Detail
                Cell c7 = row.createCell(7);
                c7.setCellValue(log.getActionDetailKh() != null ? log.getActionDetailKh() : "-");
                c7.setCellStyle(dataStyle);

                // 8: IP Address
                Cell c8 = row.createCell(8);
                c8.setCellValue(log.getIpAddress() != null ? log.getIpAddress() : "-");
                c8.setCellStyle(centerStyle);

                // 9: User Agent
                Cell c9 = row.createCell(9);
                c9.setCellValue(log.getUserAgent() != null ? log.getUserAgent() : "-");
                c9.setCellStyle(dataStyle);
            }

            int[] colWidths = {2500, 6000, 5000, 4500, 4500, 5000, 4000, 10000, 5000, 8000};
            for (int i = 0; i < columns.length; i++) {
                sheet.setColumnWidth(i, i < colWidths.length ? colWidths[i] : 5000);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("បរាជ័យក្នុងការទាញយកឯកសារ Excel: " + e.getMessage(), e);
        }
    }
}
