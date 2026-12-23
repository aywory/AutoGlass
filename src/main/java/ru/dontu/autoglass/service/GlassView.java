package ru.dontu.autoglass.service;

import java.math.BigDecimal;
import java.util.List;
import ru.dontu.autoglass.model.CarModel;
import ru.dontu.autoglass.model.GlassCard;

public record GlassView(
    Long id, String euroCode, String name, String manufacturer, Long glassTypeId, String glassType,
    String location, String configuration, BigDecimal price, String photoUrl,
    boolean published, Long supplierId, String supplierName, List<Long> modelIds,
    List<String> compatibleModels
) {
    static GlassView from(GlassCard card) {
        return new GlassView(card.getId(), card.getEuroCode(), card.getName(),
            card.getManufacturer(), card.getGlassType().getId(), card.getGlassType().getName(), card.getLocation(),
            card.getConfiguration(), card.getPrice(), card.getPhotoUrl(), card.isPublished(),
            card.getSupplier().getId(), card.getSupplier().getName(),
            card.getCompatibleModels().stream().map(CarModel::getId).sorted().toList(),
            card.getCompatibleModels().stream().map(CarModel::label).sorted().toList());
    }
}
