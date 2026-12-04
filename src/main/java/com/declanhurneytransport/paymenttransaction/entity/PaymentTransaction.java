package com.declanhurneytransport.paymenttransaction.entity;
import com.declanhurneytransport.payment.entity.Payment;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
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
    name = "\"paymenttransaction\"",
    check = {
        @CheckConstraint(
            name = "chk_payment_transaction_amount",
            constraint = "amount >= 0"
        ),
        @CheckConstraint(
            name = "chk_payment_transaction_currency",
            constraint = "currency ~ '^[A-Z]{3}$'"
        ),
        @CheckConstraint(
            name = "chk_payment_transaction_timestamps",
            constraint = """
                "responseTimestamp" IS NULL
                OR "responseTimestamp" >= "requestTimestamp"
                """
        )
    }
)
public class PaymentTransaction {
    @Id
    @Column(
        name = "id",
        nullable = false,
        updatable = false
    )
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"paymentId\"",
        nullable = false,
        foreignKey = @ForeignKey(
            name = "fk_payment_transaction_payment"
        )
    )
    private Payment payment;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"transactionType\"",
        nullable = false,
        columnDefinition = "payment_transaction_type"
    )
    private PaymentTransactionType transactionType;
    @Size(max = 100)
    @Column(
        name = "provider",
        length = 100
    )
    private String provider;
    @Size(max = 255)
    @Column(
        name = "\"providerTransactionId\"",
        length = 255
    )
    private String providerTransactionId;
    @NotNull
    @DecimalMin(value = "0.00")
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
        columnDefinition = "payment_transaction_status"
    )
    private PaymentTransactionStatus status =
        PaymentTransactionStatus.PENDING;
    @NotNull
    @Column(
        name = "\"requestTimestamp\"",
        nullable = false
    )
    private LocalDateTime requestTimestamp;
    @Column(name = "\"responseTimestamp\"")
    private LocalDateTime responseTimestamp;
    @Size(max = 100)
    @Column(
        name = "\"failureCode\"",
        length = 100
    )
    private String failureCode;
    @Column(
        name = "\"failureMessage\"",
        columnDefinition = "TEXT"
    )
    private String failureMessage;
    protected PaymentTransaction() {
        // Required by JPA
    }
    public PaymentTransaction(
        Payment payment,
        PaymentTransactionType transactionType,
        BigDecimal amount,
        String currency
    ) {
        this.payment = payment;
        this.transactionType = transactionType;
        this.amount = amount;
        this.currency = currency;
        this.status = PaymentTransactionStatus.PENDING;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = PaymentTransactionStatus.PENDING;
        }
        if (requestTimestamp == null) {
            requestTimestamp = LocalDateTime.now();
        }
    }
    /**
     * Marks the transaction as completed and records its response time.
     */
    public void markCompleted() {
        this.status = PaymentTransactionStatus.COMPLETED;
        if (this.responseTimestamp == null) {
            this.responseTimestamp = LocalDateTime.now();
        }
        this.failureCode = null;
        this.failureMessage = null;
    }
    /**
     * Marks the transaction as failed and records its response time.
     */
    public void markFailed(String failureCode, String failureMessage) {
        this.status = PaymentTransactionStatus.FAILED;
        this.failureCode = failureCode;
        this.failureMessage = failureMessage;
        if (this.responseTimestamp == null) {
            this.responseTimestamp = LocalDateTime.now();
        }
    }
    /**
     * Marks the transaction as cancelled and records its response time.
     */
    public void markCancelled() {
        this.status = PaymentTransactionStatus.CANCELLED;
        if (this.responseTimestamp == null) {
            this.responseTimestamp = LocalDateTime.now();
        }
    }
    public UUID getId() {
        return id;
    }
    public Payment getPayment() {
        return payment;
    }
    public void setPayment(Payment payment) {
        this.payment = payment;
    }
    public PaymentTransactionType getTransactionType() {
        return transactionType;
    }
    public void setTransactionType(
        PaymentTransactionType transactionType
    ) {
        this.transactionType = transactionType;
    }
    public String getProvider() {
        return provider;
    }
    public void setProvider(String provider) {
        this.provider = provider;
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
    public PaymentTransactionStatus getStatus() {
        return status;
    }
    public void setStatus(PaymentTransactionStatus status) {
        this.status = status;
    }
    public LocalDateTime getRequestTimestamp() {
        return requestTimestamp;
    }
    public void setRequestTimestamp(LocalDateTime requestTimestamp) {
        this.requestTimestamp = requestTimestamp;
    }
    public LocalDateTime getResponseTimestamp() {
        return responseTimestamp;
    }
    public void setResponseTimestamp(LocalDateTime responseTimestamp) {
        this.responseTimestamp = responseTimestamp;
    }
    public String getFailureCode() {
        return failureCode;
    }
    public void setFailureCode(String failureCode) {
        this.failureCode = failureCode;
    }
    public String getFailureMessage() {
        return failureMessage;
    }
    public void setFailureMessage(String failureMessage) {
        this.failureMessage = failureMessage;
    }
}