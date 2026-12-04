package com.declanhurneytransport.payment.entity;
import com.declanhurneytransport.booking.entity.Booking;
import com.declanhurneytransport.customer.entity.Customer;
import com.declanhurneytransport.invoice.entity.Invoice;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(
    name = "\"payment\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_payment_reference",
            columnNames = "\"paymentReference\""
        ),
        @UniqueConstraint(
            name = "uq_payment_provider_transaction",
            columnNames = {
                "\"paymentProvider\"",
                "\"providerTransactionId\""
            }
        )
    },
    check = {
        @CheckConstraint(
            name = "chk_payment_amount",
            constraint = "amount > 0"
        ),
        @CheckConstraint(
            name = "chk_payment_currency",
            constraint = "currency ~ '^[A-Z]{3}$'"
        ),
        @CheckConstraint(
            name = "chk_payment_refund_amount",
            constraint = "\"refundAmount\" >= 0 AND \"refundAmount\" <= amount"
        )
    }
)
public class Payment {
    @Id
    @Column(
        name = "id",
        nullable = false,
        updatable = false
    )
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(
        name = "\"paymentReference\"",
        nullable = false,
        length = 50
    )
    private String paymentReference;
    @NotNull
    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"customerId\"",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_payment_customer")
    )
    private Customer customer;
    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @JoinColumn(
        name = "\"bookingId\"",
        foreignKey = @ForeignKey(name = "fk_payment_booking")
    )
    private Booking booking;
    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @JoinColumn(
        name = "\"invoiceId\"",
        foreignKey = @ForeignKey(name = "fk_payment_invoice")
    )
    private Invoice invoice;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"paymentMethod\"",
        nullable = false,
        columnDefinition = "payment_method"
    )
    private PaymentMethod paymentMethod;
    @Size(max = 100)
    @Column(
        name = "\"paymentProvider\"",
        length = 100
    )
    private String paymentProvider;
    @Size(max = 255)
    @Column(
        name = "\"providerTransactionId\"",
        length = 255
    )
    private String providerTransactionId;
    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Digits(integer = 16, fraction = 2)
    @Column(
        name = "amount",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal amount;
    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(
        name = "currency",
        nullable = false,
        columnDefinition = "CHAR(3)"
    )
    private String currency;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "payment_status"
    )
    private PaymentStatus status = PaymentStatus.PENDING;
    @NotNull
    @Column(
        name = "\"paymentDate\"",
        nullable = false
    )
    private LocalDateTime paymentDate;
    @Column(
        name = "\"failureReason\"",
        columnDefinition = "TEXT"
    )
    private String failureReason;
    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 16, fraction = 2)
    @Column(
        name = "\"refundAmount\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal refundAmount = BigDecimal.ZERO;
    @Column(
        name = "notes",
        columnDefinition = "TEXT"
    )
    private String notes;
    protected Payment() {
        // Required by JPA
    }
    public Payment(
        String paymentReference,
        Customer customer,
        PaymentMethod paymentMethod,
        BigDecimal amount,
        String currency
    ) {
        this.paymentReference = paymentReference;
        this.customer = customer;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.currency = currency;
        this.status = PaymentStatus.PENDING;
        this.refundAmount = BigDecimal.ZERO;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = PaymentStatus.PENDING;
        }
        if (paymentDate == null) {
            paymentDate = LocalDateTime.now();
        }
        if (refundAmount == null) {
            refundAmount = BigDecimal.ZERO;
        }
    }
    /**
     * Returns the amount remaining after refunds.
     */
    public BigDecimal getNetAmount() {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal refund = refundAmount != null
            ? refundAmount
            : BigDecimal.ZERO;
        return amount.subtract(refund);
    }
    /**
     * Returns true when the payment has been fully refunded.
     */
    public boolean isFullyRefunded() {
        return amount != null
            && refundAmount != null
            && refundAmount.compareTo(amount) == 0;
    }
    /**
     * Returns true when any amount has been refunded.
     */
    public boolean hasRefund() {
        return refundAmount != null
            && refundAmount.compareTo(BigDecimal.ZERO) > 0;
    }
    public UUID getId() {
        return id;
    }
    public String getPaymentReference() {
        return paymentReference;
    }
    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }
    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    public Booking getBooking() {
        return booking;
    }
    public void setBooking(Booking booking) {
        this.booking = booking;
    }
    public Invoice getInvoice() {
        return invoice;
    }
    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    public String getPaymentProvider() {
        return paymentProvider;
    }
    public void setPaymentProvider(String paymentProvider) {
        this.paymentProvider = paymentProvider;
    }
    public String getProviderTransactionId() {
        return providerTransactionId;
    }
    public void setProviderTransactionId(String providerTransactionId) {
        this.providerTransactionId = providerTransactionId;
    }
    public BigDecimal getAmount() {
        return amount;
    }
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    public String getCurrency() {
        return currency;
    }
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    public PaymentStatus getStatus() {
        return status;
    }
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    public String getFailureReason() {
        return failureReason;
    }
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
    public BigDecimal getRefundAmount() {
        return refundAmount;
    }
    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}