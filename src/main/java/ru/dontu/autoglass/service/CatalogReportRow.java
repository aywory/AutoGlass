package ru.dontu.autoglass.service;

import java.math.BigDecimal;

public record CatalogReportRow(String euroCode, String name, BigDecimal price, boolean published) {
}
