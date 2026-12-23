package ru.dontu.autoglass.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "glass_cards")
public class GlassCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 40, nullable = false)
    private String euroCode;
    @Column(length = 180, nullable = false)
    private String name;
    @Column(length = 100, nullable = false)
    private String manufacturer;
    @Column(length = 100, nullable = false)
    private String location;
    @Column(length = 300, nullable = false)
    private String configuration;
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal price;
    @Column(length = 500, nullable = false)
    private String photoUrl;
    private boolean published;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "glass_type_id")
    private GlassType glassType;

    @ManyToMany
    @JoinTable(name = "glass_fitment",
        joinColumns = @JoinColumn(name = "glass_id"),
        inverseJoinColumns = @JoinColumn(name = "model_id"))
    private Set<CarModel> compatibleModels = new LinkedHashSet<>();

    public Long getId() { return id; }
    public String getEuroCode() { return euroCode; }
    public String getName() { return name; }
    public String getManufacturer() { return manufacturer; }
    public GlassType getGlassType() { return glassType; }
    public String getLocation() { return location; }
    public String getConfiguration() { return configuration; }
    public BigDecimal getPrice() { return price; }
    public String getPhotoUrl() { return photoUrl; }
    public boolean isPublished() { return published; }
    public Supplier getSupplier() { return supplier; }
    public Set<CarModel> getCompatibleModels() { return compatibleModels; }

    public void edit(String euroCode, String name, String manufacturer, GlassType glassType,
                     String location, String configuration, BigDecimal price, String photoUrl,
                     Supplier supplier, Set<CarModel> compatibleModels) {
        this.euroCode = euroCode;
        this.name = name;
        this.manufacturer = manufacturer;
        this.glassType = glassType;
        this.location = location;
        this.configuration = configuration;
        this.price = price;
        this.photoUrl = photoUrl;
        this.supplier = supplier;
        this.compatibleModels.clear();
        this.compatibleModels.addAll(compatibleModels);
    }

    public void setPublished(boolean published) {
        this.published = published;
    }
}
