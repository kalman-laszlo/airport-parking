package airportparking.app.database.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_line")
public class OrderLine extends AbstractEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_price_id", nullable = false)
    private UnitPrice unitPrice;

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public UnitPrice getUnitPrice() { return unitPrice; }
    public void setUnitPrice(UnitPrice unitPrice) { this.unitPrice = unitPrice; }
}
