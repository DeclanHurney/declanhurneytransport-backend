package com.declanhurneytransport.tax.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(name = "\"tax\"")
public class Tax {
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
    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}$")
    @Column(name = "\"countryCode\"", nullable = false, length = 2)
    private String countryCode;
    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    @Column(name = "rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal rate;
    @NotNull
    @Column(name = "\"effectiveFrom\"", nullable = false)
    private LocalDate effectiveFrom;
    @Column(name = "\"effectiveTo\"")
    private LocalDate effectiveTo;
    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active = true;
    protected Tax() {
        // Required by JPA
    }
    public Tax(
            String code,
            String name,
            String countryCode,
            BigDecimal rate,
            LocalDate effectiveFrom
    ) {
        this.code = code;
        this.name = name;
        this.countryCode = countryCode;
        this.rate = rate;
        this.effectiveFrom = effectiveFrom;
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
     * Checks whether this tax rate is effective on the supplied date.
     * Both effective date boundaries are inclusive.
     */
    public boolean isEffectiveOn(LocalDate date) {
        if (date == null
                || effectiveFrom == null
                || date.isBefore(effectiveFrom)) {
            return false;
        }
        return effectiveTo == null || !date.isAfter(effectiveTo);
    }
    /**
     * Checks whether this tax rate is active and effective
     * on the supplied date.
     */
    public boolean isApplicableOn(LocalDate date) {
        return Boolean.TRUE.equals(active) && isEffectiveOn(date);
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
    public String getCountryCode() {
        return countryCode;
    }
    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }
    public BigDecimal getRate() {
        return rate;
    }
    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }
    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }
    public void setEffectiveFrom(LocalDate effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }
    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }
    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
}