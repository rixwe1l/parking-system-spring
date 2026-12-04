package com.example.parkingsystem.service;

import com.example.parkingsystem.entity.Client;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelReportService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public byte[] generateClientsReport(List<Client> clients) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Отчёт по клиентам");

            // Стиль шапки таблицы
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorders(headerStyle);

            // Стиль обычных ячеек
            CellStyle dataStyle = workbook.createCellStyle();
            setBorders(dataStyle);

            // Строка заголовков
            String[] headers = {"ID", "ФИО", "Телефон", "Статус", "Нарушения", "Дата регистрации"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Строки с данными клиентов
            int rowIdx = 1;
            for (Client c : clients) {
                Row row = sheet.createRow(rowIdx++);

                Cell idCell = row.createCell(0);
                idCell.setCellValue(c.getId() != null ? c.getId() : 0);
                idCell.setCellStyle(dataStyle);

                Cell nameCell = row.createCell(1);
                nameCell.setCellValue(c.getFullName() != null ? c.getFullName() : "");
                nameCell.setCellStyle(dataStyle);

                Cell phoneCell = row.createCell(2);
                phoneCell.setCellValue(c.getPhone() != null ? c.getPhone() : "");
                phoneCell.setCellStyle(dataStyle);

                Cell statusCell = row.createCell(3);
                statusCell.setCellValue(c.getStatus() != null ? c.getStatus().getName() : "—");
                statusCell.setCellStyle(dataStyle);

                Cell violationsCell = row.createCell(4);
                violationsCell.setCellValue(c.getViolationCount());
                violationsCell.setCellStyle(dataStyle);

                Cell dateCell = row.createCell(5);
                dateCell.setCellValue(c.getRegisteredAt() != null ? c.getRegisteredAt().format(FORMATTER) : "—");
                dateCell.setCellStyle(dataStyle);
            }

            // Итоговая строка с формулами Excel
            if (rowIdx > 1) {
                Row totalRow = sheet.createRow(rowIdx);
                Cell labelCell = totalRow.createCell(0);
                labelCell.setCellValue("Итого клиентов:");
                labelCell.setCellStyle(headerStyle);

                Cell countCell = totalRow.createCell(1);
                countCell.setCellFormula("COUNTA(B2:B" + rowIdx + ")");
                countCell.setCellStyle(headerStyle);

                Cell sumViolationsCell = totalRow.createCell(4);
                sumViolationsCell.setCellFormula("SUM(E2:E" + rowIdx + ")");
                sumViolationsCell.setCellStyle(headerStyle);
            }

            // Подбор ширины столбцов
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1024);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void setBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}