package ru.dontu.autoglass.service;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class GlassForm {
    @NotBlank(message = "Укажите еврокод")
    @Size(max = 40, message = "Еврокод должен содержать до 40 символов")
    private String euroCode;

    @NotBlank(message = "Укажите наименование")
    @Size(max = 180, message = "Наименование должно содержать до 180 символов")
    private String name;

    @Size(max = 100, message = "Укажите до 100 символов")
    private String manufacturer;

    @NotNull(message = "Выберите тип стекла")
    @Positive(message = "Выберите тип стекла из справочника")
    private Long glassTypeId;

    @Size(max = 100, message = "Укажите до 100 символов")
    private String location;

    @Size(max = 300, message = "Укажите до 300 символов")
    private String configuration;

    @NotNull(message = "Укажите цену")
    @DecimalMin(value = "0", inclusive = false, message = "Цена должна быть больше нуля")
    @Digits(integer = 10, fraction = 2, message = "Укажите цену с точностью до двух знаков")
    private BigDecimal price;

    @Size(max = 500, message = "Укажите ссылку длиной до 500 символов")
    private String photoUrl;

    @NotNull(message = "Выберите поставщика")
    @Positive(message = "Выберите поставщика из справочника")
    private Long supplierId;

    @NotEmpty(message = "Отметьте хотя бы одну совместимую модель")
    private List<@NotNull @Positive Long> modelIds = new ArrayList<>();

    public String getEuroCode() { return euroCode; }
    public void setEuroCode(String euroCode) { this.euroCode = euroCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public Long getGlassTypeId() { return glassTypeId; }
    public void setGlassTypeId(Long glassTypeId) { this.glassTypeId = glassTypeId; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getConfiguration() { return configuration; }
    public void setConfiguration(String configuration) { this.configuration = configuration; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public List<Long> getModelIds() { return modelIds; }
    public void setModelIds(List<Long> modelIds) { this.modelIds = modelIds; }

    public static GlassForm from(GlassView card) {
        GlassForm form = new GlassForm();
        form.euroCode = card.euroCode();
        form.name = card.name();
        form.manufacturer = card.manufacturer();
        form.glassTypeId = card.glassTypeId();
        form.location = card.location();
        form.configuration = card.configuration();
        form.price = card.price();
        form.photoUrl = card.photoUrl();
        form.supplierId = card.supplierId();
        form.modelIds = new ArrayList<>(card.modelIds());
        return form;
    }
}
