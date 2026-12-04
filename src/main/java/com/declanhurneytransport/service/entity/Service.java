package com.declanhurneytransport.service.entity;
import com.declanhurneytransport.vehicletype.entity.VehicleType;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.UUID;
@Entity
@Table(
    name = "\"service\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_service_code",
            columnNames = "code"
        )
    }
)
public class Service {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(name = "code", nullable = false, length = 50)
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
        name = "\"serviceType\"",
        nullable = false,
        columnDefinition = "service_type"
    )
    private ServiceType serviceType;
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(
        name = "\"vehicleTypeId\"",
        referencedColumnName = "id",
        foreignKey = @ForeignKey(name = "fk_service_vehicle_type")
    )
    private VehicleType vehicleType;
    @PositiveOrZero
    @Column(name = "\"minimumPassengers\"")
    private Integer minimumPassengers;
    @PositiveOrZero
    @Column(name = "\"maximumPassengers\"")
    private Integer maximumPassengers;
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
    @Column(name = "active", nullable = false)
    private Boolean active = true;
    protected Service() {
        // Required by JPA.
    }
    public Service(
        String code,
        String name,
        ServiceType serviceType,
        PricingModel pricingModel
    ) {
        this.code = code;
        this.name = name;
        this.serviceType = serviceType;
        this.pricingModel = pricingModel;
        this.active = true;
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
    public UUID getId() {
        return id;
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
    public ServiceType getServiceType() {
        return serviceType;
    }
    public void setServiceType(ServiceType serviceType) {
        this.serviceType = serviceType;
    }
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }
    public Integer getMinimumPassengers() {
        return minimumPassengers;
    }
    public void setMinimumPassengers(Integer minimumPassengers) {
        this.minimumPassengers = minimumPassengers;
    }
    public Integer getMaximumPassengers() {
        return maximumPassengers;
    }
    public void setMaximumPassengers(Integer maximumPassengers) {
        this.maximumPassengers = maximumPassengers;
    }
    public PricingModel getPricingModel() {
        return pricingModel;
    }
    public void setPricingModel(PricingModel pricingModel) {
        this.pricingModel = pricingModel;
    }
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
}