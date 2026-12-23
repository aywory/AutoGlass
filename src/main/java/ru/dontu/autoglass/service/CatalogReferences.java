package ru.dontu.autoglass.service;

import java.util.List;

public record CatalogReferences(List<Option> suppliers, List<Option> types, List<Option> models) {
    public record Option(long id, String label) {}
}
