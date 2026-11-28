package ru.dontu.autoglass.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

@Component
public class CatalogExcelReport {
    private static final String[] HEADERS = {
        "Еврокод", "Наименование", "Цена, руб.", "Статус"
    };
    private static final int[] WIDTHS = { 22, 52, 16, 22 };

    public byte[] create(List<CatalogReportRow> cards) throws IOException {
        try (var book = new XSSFWorkbook(); var output = new ByteArrayOutputStream()) {
            var sheet = book.createSheet("Каталог");
            var title = sheet.createRow(0);
            title.setHeightInPoints(28);
            var titleCell = title.createCell(0);
            titleCell.setCellValue("Перечень карточек автостёкол");
            var titleFont = book.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            var titleStyle = book.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, HEADERS.length - 1));

            var headerStyle = book.createCellStyle();
            var headerFont = book.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            var header = sheet.createRow(1);
            header.setHeightInPoints(21);
            for (int column = 0; column < HEADERS.length; column++) {
                var cell = header.createCell(column);
                cell.setCellValue(HEADERS[column]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(column, WIDTHS[column] * 256);
            }

            var textStyle = book.createCellStyle();
            textStyle.setWrapText(true);
            textStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            CellStyle priceStyle = book.createCellStyle();
            priceStyle.setDataFormat(book.createDataFormat().getFormat("#,##0.00"));
            priceStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            int rowIndex = 2;
            for (CatalogReportRow card : cards) {
                var row = sheet.createRow(rowIndex++);
                writeText(row, 0, card.euroCode(), textStyle);
                writeText(row, 1, card.name(), textStyle);
                var price = row.createCell(2);
                price.setCellValue(card.price().doubleValue());
                price.setCellStyle(priceStyle);
                String status = card.published() ? "Опубликована" : "Не опубликована";
                writeText(row, 3, status, textStyle);
            }

            sheet.createFreezePane(0, 2);
            sheet.setAutoFilter(new CellRangeAddress(1, rowIndex - 1, 0, HEADERS.length - 1));
            book.write(output);
            return output.toByteArray();
        }
    }

    private static void writeText(Row row, int column, String value, CellStyle style) {
        var cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}
