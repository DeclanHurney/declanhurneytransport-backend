package com.declanhurneytransport.surcharge.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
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
import java.util.UUID;
@Entity
@Table(name = "\"surcharge\"")
public class Surcharge {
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
        name = "\"calculationType\"",
        nullable = false,
        columnDefinition = "surcharge_calculation_type"
    )
    private SurchargeCalculationType calculationType;
    @DecimalMin("0.00")
    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount;
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    @Column(name = "percentage", precision = 5, scale = 2)
    private BigDecimal percentage;
    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active = true;
    protected Surcharge() {
        // Required by JPA
    }
    public Surcharge(
            String code,
            String name,
            SurchargeCalculationType calculationType
    ) {
        this.code = code;
        this.name = name;
        this.calculationType = calculationType;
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
     * Validates that the value required by the selected calculation
     * type has been provided.
     *
     * The database constraint also enforces this requirement.
     */
    public boolean hasRequiredCalculationValue() {
        if (calculationType == null) {
            return false;
        }
        return switch (calculationType) {
            case FIXED_AMOUNT -> amount != null;
            case PERCENTAGE -> percentage != null;
        };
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
    public SurchargeCalculationType getCalculationType() {
        return calculationType;
    }
    public void setCalculationType(
            SurchargeCalculationType calculationType
    ) {
        this.calculationType = calculationType;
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
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
}