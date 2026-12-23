package ru.dontu.autoglass.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.dontu.autoglass.repository.CatalogReportRepository;
import ru.dontu.autoglass.service.CatalogExcelReport;
import ru.dontu.autoglass.service.GlassCatalogService;

@Controller
@RequestMapping("/catalog")
public class CatalogReportController {
    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private final GlassCatalogService catalog;
    private final CatalogReportRepository statistics;
    private final CatalogExcelReport excel;

    public CatalogReportController(GlassCatalogService catalog, CatalogReportRepository statistics,
                                   CatalogExcelReport excel) {
        this.catalog = catalog;
        this.statistics = statistics;
        this.excel = excel;
    }

    @GetMapping("/reports")
    public String reports() {
        return "catalog/reports";
    }

    @GetMapping(value = "/report.xlsx", produces = XLSX)
    public ResponseEntity<byte[]> downloadReport(@RequestParam(defaultValue = "") String q) throws IOException {
        return attachment("Перечень карточек автостёкол", excel.create(catalog.reportRows(q)));
    }

    @GetMapping(value = "/reports/assortment.xlsx", produces = XLSX)
    public ResponseEntity<byte[]> downloadAssortment() throws IOException {
        return attachment("Ассортимент по поставщикам и типам", excel.assortment(statistics.assortment()));
    }

    @GetMapping(value = "/reports/published-models.xlsx", produces = XLSX)
    public ResponseEntity<byte[]> downloadPublishedByModel() throws IOException {
        return attachment("Опубликованные карточки по моделям", excel.publishedByModel(statistics.publishedByModel()));
    }

    private static ResponseEntity<byte[]> attachment(String title, byte[] bytes) {
        String disposition = ContentDisposition.attachment()
            .filename(title + ".xlsx", StandardCharsets.UTF_8).build().toString();
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, disposition)
            .cacheControl(CacheControl.noStore()).body(bytes);
    }
}
