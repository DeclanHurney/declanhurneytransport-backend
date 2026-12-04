package com.declanhurneytransport.vehicletype.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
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
    name = "\"vehicletype\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_vehicle_type_code",
            columnNames = "code"
        )
    }
)
public class VehicleType {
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
    @PositiveOrZero
    @Column(name = "\"passengerCapacity\"", nullable = false)
    private Integer passengerCapacity;
    @NotNull
    @PositiveOrZero
    @Column(name = "\"luggageCapacity\"", nullable = false)
    private Integer luggageCapacity;
    @NotNull
    @PositiveOrZero
    @Column(
        name = "\"wheelchairCapacity\"",
        nullable = false
    )
    private Integer wheelchairCapacity = 0;
    @NotNull
    @PositiveOrZero
    @Column(
        name = "\"standingCapacity\"",
        nullable = false
    )
    private Integer standingCapacity = 0;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"vehicleClass\"",
        nullable = false,
        columnDefinition = "vehicle_class"
    )
    private VehicleClass vehicleClass;
    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active = true;
    protected VehicleType() {
        // Required by JPA.
    }
    public VehicleType(
        String code,
        String name,
        int passengerCapacity,
        int luggageCapacity,
        VehicleClass vehicleClass
    ) {
        this.code = code;
        this.name = name;
        this.passengerCapacity = passengerCapacity;
        this.luggageCapacity = luggageCapacity;
        this.vehicleClass = vehicleClass;
        this.wheelchairCapacity = 0;
        this.standingCapacity = 0;
        this.active = true;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (wheelchairCapacity == null) {
            wheelchairCapacity = 0;
        }
        if (standingCapacity == null) {
            standingCapacity = 0;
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
    public Integer getPassengerCapacity() {
        return passengerCapacity;
    }
    public void setPassengerCapacity(Integer passengerCapacity) {
        this.passengerCapacity = passengerCapacity;
    }
    public Integer getLuggageCapacity() {
        return luggageCapacity;
    }
    public void setLuggageCapacity(Integer luggageCapacity) {
        this.luggageCapacity = luggageCapacity;
    }
    public Integer getWheelchairCapacity() {
        return wheelchairCapacity;
    }
    public void setWheelchairCapacity(Integer wheelchairCapacity) {
        this.wheelchairCapacity = wheelchairCapacity;
    }
    public Integer getStandingCapacity() {
        return standingCapacity;
    }
    public void setStandingCapacity(Integer standingCapacity) {
        this.standingCapacity = standingCapacity;
    }
    public VehicleClass getVehicleClass() {
        return vehicleClass;
    }
    public void setVehicleClass(VehicleClass vehicleClass) {
        this.vehicleClass = vehicleClass;
    }
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
}