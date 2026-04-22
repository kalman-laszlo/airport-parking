package airportparking.app.database.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product")
public class Product extends AbstractEntity {

    @Column(name = "available_from", nullable = false)
    private OffsetDateTime availableFrom;

    @Column(name = "available_to")
    private OffsetDateTime availableTo;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit", nullable = false)
    private ProductUnitType unit;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("amount ASC")
    private List<UnitPrice> unitPrices = new ArrayList<>();

    public OffsetDateTime getAvailableFrom() { return availableFrom; }
    public void setAvailableFrom(OffsetDateTime availableFrom) { this.availableFrom = availableFrom; }

    public OffsetDateTime getAvailableTo() { return availableTo; }
    public void setAvailableTo(OffsetDateTime availableTo) { this.availableTo = availableTo; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ProductUnitType getUnit() { return unit; }
    public void setUnit(ProductUnitType unit) { this.unit = unit; }

    public List<UnitPrice> getUnitPrices() { return unitPrices; }
    public void setUnitPrices(List<UnitPrice> unitPrices) { this.unitPrices = unitPrices; }
}
