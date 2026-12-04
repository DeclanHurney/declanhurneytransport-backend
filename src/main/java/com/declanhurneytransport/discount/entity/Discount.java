package com.declanhurneytransport.discount.entity;
import com.declanhurneytransport.contract.entity.Contract;
import com.declanhurneytransport.customer.entity.Customer;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(
    name = "\"discount\"",
    indexes = {
        @Index(name = "idx_discount_customer_id", columnList = "\"customerId\""),
        @Index(name = "idx_discount_contract_id", columnList = "\"contractId\""),
        @Index(name = "idx_discount_type", columnList = "\"discountType\""),
        @Index(name = "idx_discount_valid_from", columnList = "\"validFrom\""),
        @Index(name = "idx_discount_valid_until", columnList = "\"validUntil\""),
        @Index(name = "idx_discount_active", columnList = "active")
    }
)
public class Discount {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(name = "code", nullable = false, length = 50, unique = true)
    private String code;
    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"discountType\"",
        nullable = false,
        columnDefinition = "discount_type"
    )
    private DiscountType discountType;
    @DecimalMin("0.00")
    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount;
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    @Column(name = "percentage", precision = 5, scale = 2)
    private BigDecimal percentage;
    @NotNull
    @Column(name = "\"validFrom\"", nullable = false)
    private LocalDate validFrom;
    @Column(name = "\"validUntil\"")
    private LocalDate validUntil;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"customerId\"")
    private Customer customer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"contractId\"")
    private Contract contract;
    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active = true;
    protected Discount() {
        // Required by JPA
    }
    public Discount(
            String code,
            String name,
            DiscountType discountType,
            LocalDate validFrom
    ) {
        this.code = code;
        this.name = name;
        this.discountType = discountType;
        this.validFrom = validFrom;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (active == null) {
            active = true;
        }
    }
    /**
     * Checks whether the discount is valid on the supplied date.
     * The start and end dates are inclusive.
     */
    public boolean isValidOn(LocalDate date) {
        if (date == null || validFrom == null || date.isBefore(validFrom)) {
            return false;
        }
        return validUntil == null || !date.isAfter(validUntil);
    }
    /**
     * Checks whether the required calculation value is present
     * for the selected discount type.
     */
    public boolean hasRequiredCalculationValue() {
        if (discountType == null) {
            return false;
        }
        return switch (discountType) {
            case FIXED_AMOUNT -> amount != null;
            case PERCENTAGE -> percentage != null;
        };
    }
    /**
     * Checks the discount's basic applicability.
     *
     * Customer and contract-specific applicability should also
     * be checked by the service layer.
     */
    public boolean isApplicableOn(LocalDate date) {
        return Boolean.TRUE.equals(active)
                && isValidOn(date)
                && hasRequiredCalculationValue();
    }
    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public DiscountType getDiscountType() {
        return discountType;
    }
    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }
    public BigDecimal getAmount() {
        return amount;
    }
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    public BigDecimal getPercentage() {
        return percentage;
    }
    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }
    public LocalDate getValidFrom() {
        return validFrom;
    }
    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }
    public LocalDate getValidUntil() {
        return validUntil;
    }
    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }
    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    public Contract getContract() {
        return contract;
    }
    public void setContract(Contract contract) {
        this.contract = contract;
    }
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
}
