package com.declanhurneytransport.rate.entity;
import com.declanhurneytransport.location.entity.Location;
import com.declanhurneytransport.ratecard.entity.RateCard;
import com.declanhurneytransport.service.entity.PricingModel;
import com.declanhurneytransport.service.entity.Service;
import com.declanhurneytransport.vehicletype.entity.VehicleType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(name = "\"rate\"")
public class Rate {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"rateCardId\"", nullable = false)
    private RateCard rateCard;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"serviceId\"", nullable = false)
    private Service service;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"vehicleTypeId\"")
    private VehicleType vehicleType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"originLocationId\"")
    private Location originLocation;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"destinationLocationId\"")
    private Location destinationLocation;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"pricingModel\"",
        nullable = false,
        columnDefinition = "pricing_model"
    )
    private PricingModel pricingModel;
    @NotNull
    @DecimalMin("0.00")
    @Column(
        name = "\"basePrice\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal basePrice = BigDecimal.ZERO;
    @DecimalMin("0.00")
    @Column(
        name = "\"pricePerKm\"",
        precision = 18,
        scale = 2
    )
    private BigDecimal pricePerKm;
    @DecimalMin("0.00")
    @Column(
        name = "\"pricePerHour\"",
        precision = 18,
        scale = 2
    )
    private BigDecimal pricePerHour;
    @DecimalMin("0.00")
    @Column(
        name = "\"pricePerPassenger\"",
        precision = 18,
        scale = 2
    )
    private BigDecimal pricePerPassenger;
    @NotNull
    @DecimalMin("0.00")
    @Column(
        name = "\"minimumCharge\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal minimumCharge = BigDecimal.ZERO;
    @NotNull
    @Column(name = "\"validFrom\"", nullable = false)
    private LocalDate validFrom;
    @Column(name = "\"validUntil\"")
    private LocalDate validUntil;
    protected Rate() {
        // Required by JPA
    }
    public Rate(
            RateCard rateCard,
            Service service,
            PricingModel pricingModel,
            LocalDate validFrom
    ) {
        this.rateCard = rateCard;
        this.service = service;
        this.pricingModel = pricingModel;
        this.validFrom = validFrom;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (basePrice == null) {
            basePrice = BigDecimal.ZERO;
        }
        if (minimumCharge == null) {
            minimumCharge = BigDecimal.ZERO;
        }
    }
    /**
     * Checks whether this rate is valid on the supplied date.
     * Both validity boundaries are inclusive.
     */
    public boolean isValidOn(LocalDate date) {
        if (date == null || validFrom == null || date.isBefore(validFrom)) {
            return false;
        }
        return validUntil == null || !date.isAfter(validUntil);
    }
    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public RateCard getRateCard() {
        return rateCard;
    }
    public void setRateCard(RateCard rateCard) {
        this.rateCard = rateCard;
    }
    public Service getService() {
        return service;
    }
    public void setService(Service service) {
        this.service = service;
    }
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }
    public Location getOriginLocation() {
        return originLocation;
    }
    public void setOriginLocation(Location originLocation) {
        this.originLocation = originLocation;
    }
    public Location getDestinationLocation() {
        return destinationLocation;
    }
    public void setDestinationLocation(Location destinationLocation) {
        this.destinationLocation = destinationLocation;
    }
    public PricingModel getPricingModel() {
        return pricingModel;
    }
    public void setPricingModel(PricingModel pricingModel) {
        this.pricingModel = pricingModel;
    }
    public BigDecimal getBasePrice() {
        return basePrice;
    }
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }
    public BigDecimal getPricePerKm() {
        return pricePerKm;
    }
    public void setPricePerKm(BigDecimal pricePerKm) {
        this.pricePerKm = pricePerKm;
    }
    public BigDecimal getPricePerHour() {
        return pricePerHour;
    }
    public void setPricePerHour(BigDecimal pricePerHour) {
        this.pricePerHour = pricePerHour;
    }
    public BigDecimal getPricePerPassenger() {
        return pricePerPassenger;
    }
    public void setPricePerPassenger(BigDecimal pricePerPassenger) {
        this.pricePerPassenger = pricePerPassenger;
    }
    public BigDecimal getMinimumCharge() {
        return minimumCharge;
    }
    public void setMinimumCharge(BigDecimal minimumCharge) {
        this.minimumCharge = minimumCharge;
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
}
