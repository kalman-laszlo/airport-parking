package airportparking.app.database.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "orders")
public class Order extends AbstractEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Column(name = "total_price", precision = 10)
    private BigDecimal totalPrice;

    @Column(name = "invoice_no", length = 50)
    private String invoiceNo;

    @Column(name = "invoice_email_sent")
    private boolean invoiceEmailSent;

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public String getInvoiceNo() { return invoiceNo; }
    public void setInvoiceNo(String invoiceNo) { this.invoiceNo = invoiceNo; }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "billing_information_id")
    private BillingInformation billingInformation;

    public boolean isInvoiceEmailSent() { return invoiceEmailSent; }
    public void setInvoiceEmailSent(boolean invoiceEmailSent) { this.invoiceEmailSent = invoiceEmailSent; }

    public BillingInformation getBillingInformation() { return billingInformation; }
    public void setBillingInformation(BillingInformation billingInformation) { this.billingInformation = billingInformation; }

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("lastUpdated ASC")
    private List<OrderLine> details = new ArrayList<>();

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)
    @OrderBy("paymentDate ASC")
    private Set<PaymentHistory> payments = new LinkedHashSet<>();

    public List<OrderLine> getDetails() { return details; }
    public void setDetails(List<OrderLine> details) { this.details = details; }

    public Set<PaymentHistory> getPayments() { return payments; }
    public void setPayments(Set<PaymentHistory> payments) { this.payments = payments; }
}
