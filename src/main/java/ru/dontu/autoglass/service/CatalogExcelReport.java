package ru.dontu.autoglass.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import ru.dontu.autoglass.repository.CatalogReportRepository.AssortmentRow;
import ru.dontu.autoglass.repository.CatalogReportRepository.ModelRow;

@Component
public class CatalogExcelReport {
    private record Column(String title, int width) {}

    public byte[] create(List<CatalogReportRow> cards) throws IOException {
        return workbook("Каталог", "Перечень карточек автостёкол",
            List.of(new Column("Еврокод", 18), new Column("Наименование", 50),
                new Column("Цена, руб.", 16), new Column("Статус", 22)),
            cards.stream().map(c -> List.<Object>of(c.euroCode(), c.name(), c.price(),
                c.published() ? "Опубликована" : "Не опубликована")).toList());
    }

    public byte[] assortment(List<AssortmentRow> rows) throws IOException {
        return workbook("Ассортимент", "Ассортимент по поставщикам и типам стёкол",
            List.of(new Column("Поставщик", 24), new Column("Тип стекла", 34),
                new Column("Число карточек", 21), new Column("Средняя цена, руб.", 23)),
            rows.stream().map(r -> List.<Object>of(r.supplier(), r.type(), r.quantity(), r.averagePrice())).toList());
    }

    public byte[] publishedByModel(List<ModelRow> rows) throws IOException {
        return workbook("По моделям", "Опубликованные карточки по маркам и моделям",
            List.of(new Column("Марка", 24), new Column("Модель", 27),
                new Column("Число карточек", 22)),
            rows.stream().map(r -> List.<Object>of(r.make(), r.model(), r.quantity())).toList());
    }

    private byte[] workbook(String sheetName, String title, List<Column> columns,
                            List<List<Object>> rows) throws IOException {
        try (var book = new XSSFWorkbook(); var output = new ByteArrayOutputStream()) {
            var sheet = book.createSheet(sheetName);
            var titleRow = sheet.createRow(0);
            titleRow.setHeightInPoints(28);
            var titleCell = titleRow.createCell(0);
            titleCell.setCellValue(title);
            var titleFont = book.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            var titleStyle = book.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            titleCell.setCellStyle(titleStyle);
            int lastColumn = columns.size() - 1;
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, lastColumn));

            var headerStyle = book.createCellStyle();
            var headerFont = book.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            var header = sheet.createRow(1);
            header.setHeightInPoints(22);
            for (int i = 0; i < columns.size(); i++) {
                var cell = header.createCell(i);
                cell.setCellValue(columns.get(i).title());
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, columns.get(i).width() * 256);
            }

            var textStyle = book.createCellStyle();
            textStyle.setWrapText(true);
            textStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            var moneyStyle = book.createCellStyle();
            moneyStyle.setDataFormat(book.createDataFormat().getFormat("#,##0.00"));
            moneyStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            var countStyle = book.createCellStyle();
            countStyle.setDataFormat(book.createDataFormat().getFormat("#,##0"));
            countStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            int rowIndex = 2;
            for (List<Object> values : rows) {
                var row = sheet.createRow(rowIndex++);
                for (int i = 0; i < values.size(); i++) {
                    var cell = row.createCell(i);
                    Object value = values.get(i);
                    if (value instanceof BigDecimal price) {
                        cell.setCellValue(price.doubleValue());
                        cell.setCellStyle(moneyStyle);
                    } else if (value instanceof Number count) {
                        cell.setCellValue(count.doubleValue());
                        cell.setCellStyle(countStyle);
                    } else {
                        cell.setCellValue(value.toString());
                        cell.setCellStyle(textStyle);
                    }
                }
            }

            int lastRow = rowIndex - 1;
            sheet.createFreezePane(0, 2);
            sheet.setAutoFilter(new CellRangeAddress(1, lastRow, 0, lastColumn));
            sheet.setAutobreaks(true);
            sheet.setFitToPage(true);
            var print = sheet.getPrintSetup();
            print.setPaperSize(PrintSetup.A4_PAPERSIZE);
            print.setLandscape(true);
            print.setFitWidth((short) 1);
            print.setFitHeight((short) 0);
            sheet.setRepeatingRows(new CellRangeAddress(0, 1, -1, -1));
            book.setPrintArea(0, 0, lastColumn, 0, lastRow);
            book.write(output);
            return output.toByteArray();
        }
    }
}
