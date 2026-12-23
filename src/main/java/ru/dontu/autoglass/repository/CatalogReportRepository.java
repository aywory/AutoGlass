package ru.dontu.autoglass.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogReportRepository {
    public record AssortmentRow(String supplier, String type, long quantity, BigDecimal averagePrice) {}
    public record ModelRow(String make, String model, long quantity) {}

    private final JdbcTemplate jdbc;

    public CatalogReportRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<AssortmentRow> assortment() {
        return jdbc.query("""
            SELECT s.name AS supplier, t.name AS glass_type,
                   COUNT(*) AS quantity, ROUND(AVG(c.price), 2) AS average_price
            FROM glass_cards c
            JOIN suppliers s ON s.id = c.supplier_id
            JOIN glass_types t ON t.id = c.glass_type_id
            GROUP BY s.id, s.name, t.id, t.name
            ORDER BY s.name, t.name
            """, (row, index) -> new AssortmentRow(row.getString("supplier"), row.getString("glass_type"),
                row.getLong("quantity"), row.getBigDecimal("average_price")));
    }

    public List<ModelRow> publishedByModel() {
        return jdbc.query("""
            SELECT m.make, m.model, COUNT(DISTINCT c.id) AS quantity
            FROM car_models m
            LEFT JOIN glass_fitment f ON f.model_id = m.id
            LEFT JOIN glass_cards c ON c.id = f.glass_id AND c.published
            GROUP BY m.make, m.model
            ORDER BY m.make, m.model
            """, (row, index) -> new ModelRow(row.getString("make"), row.getString("model"),
                row.getLong("quantity")));
    }
}
