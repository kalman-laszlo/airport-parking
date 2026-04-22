package airportparking.app.database.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "payment_history")
public class PaymentHistory extends AbstractEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "payment_date", nullable = false)
    private OffsetDateTime paymentDate;

    @Column(name = "amount", nullable = false, precision = 10)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "stage", nullable = false)
    private TimeOfPaymentType stage;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false)
    private PaymentMethodType method;

    @Column(name = "comment", length = 500)
    private String comment;

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public OffsetDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(OffsetDateTime paymentDate) { this.paymentDate = paymentDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TimeOfPaymentType getStage() { return stage; }
    public void setStage(TimeOfPaymentType stage) { this.stage = stage; }

    public PaymentMethodType getMethod() { return method; }
    public void setMethod(PaymentMethodType method) { this.method = method; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
