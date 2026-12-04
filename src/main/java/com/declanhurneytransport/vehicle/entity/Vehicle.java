package com.declanhurneytransport.vehicle.entity;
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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(
    name = "\"vehicle\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_vehicle_number",
            columnNames = "\"vehicleNumber\""
        ),
        @UniqueConstraint(
            name = "uq_vehicle_registration_number",
            columnNames = "\"registrationNumber\""
        ),
        @UniqueConstraint(
            name = "uq_vehicle_vin",
            columnNames = "vin"
        )
    }
)
public class Vehicle {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(
        name = "\"vehicleNumber\"",
        nullable = false,
        length = 50
    )
    private String vehicleNumber;
    @NotBlank
    @Size(max = 50)
    @Column(
        name = "\"registrationNumber\"",
        nullable = false,
        length = 50
    )
    private String registrationNumber;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"vehicleTypeId\"",
        referencedColumnName = "id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_vehicle_vehicle_type")
    )
    private VehicleType vehicleType;
    @Size(max = 100)
    @Column(name = "make", length = 100)
    private String make;
    @Size(max = 100)
    @Column(name = "model", length = 100)
    private String model;
    @Min(1886)
    @Max(2100)
    @Column(name = "year")
    private Integer year;
    @Size(max = 50)
    @Column(name = "colour", length = 50)
    private String colour;
    @Size(max = 50)
    @Column(name = "vin", length = 50, unique = true)
    private String vin;
    @PositiveOrZero
    @Column(name = "\"passengerCapacity\"")
    private Integer passengerCapacity;
    @PositiveOrZero
    @Column(name = "\"luggageCapacity\"")
    private Integer luggageCapacity;
    @NotNull
    @Column(
        name = "\"wheelchairAccessible\"",
        nullable = false
    )
    private Boolean wheelchairAccessible = false;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "vehicle_status"
    )
    private VehicleStatus status = VehicleStatus.AVAILABLE;
    @DecimalMin("0.00")
    @Column(name = "\"currentMileage\"", precision = 12, scale = 2)
    private BigDecimal currentMileage;
    @Column(name = "\"lastServiceDate\"")
    private LocalDate lastServiceDate;
    @Column(name = "\"nextServiceDate\"")
    private LocalDate nextServiceDate;
    @Column(name = "\"insuranceExpiryDate\"")
    private LocalDate insuranceExpiryDate;
    @Column(name = "\"inspectionExpiryDate\"")
    private LocalDate inspectionExpiryDate;
    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active = true;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    protected Vehicle() {
        // Required by JPA.
    }
    public Vehicle(
        String vehicleNumber,
        String registrationNumber,
        VehicleType vehicleType
    ) {
        this.vehicleNumber = vehicleNumber;
        this.registrationNumber = registrationNumber;
        this.vehicleType = vehicleType;
        this.wheelchairAccessible = false;
        this.status = VehicleStatus.AVAILABLE;
        this.active = true;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (wheelchairAccessible == null) {
            wheelchairAccessible = false;
        }
        if (status == null) {
            status = VehicleStatus.AVAILABLE;
        }
        if (active == null) {
            active = true;
        }
    }
    public UUID getId() {
        return id;
    }
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
    public String getRegistrationNumber() {
        return registrationNumber;
    }
    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }
    public String getMake() {
        return make;
    }
    public void setMake(String make) {
        this.make = make;
    }
    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public Integer getYear() {
        return year;
    }
    public void setYear(Integer year) {
        this.year = year;
    }
    public String getColour() {
        return colour;
    }
    public void setColour(String colour) {
        this.colour = colour;
    }
    public String getVin() {
        return vin;
    }
    public void setVin(String vin) {
        this.vin = vin;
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
    public Boolean getWheelchairAccessible() {
        return wheelchairAccessible;
    }
    public void setWheelchairAccessible(Boolean wheelchairAccessible) {
        this.wheelchairAccessible = wheelchairAccessible;
    }
    public VehicleStatus getStatus() {
        return status;
    }
    public void setStatus(VehicleStatus status) {
        this.status = status;
    }
    public BigDecimal getCurrentMileage() {
        return currentMileage;
    }
    public void setCurrentMileage(BigDecimal currentMileage) {
        this.currentMileage = currentMileage;
    }
    public LocalDate getLastServiceDate() {
        return lastServiceDate;
    }
    public void setLastServiceDate(LocalDate lastServiceDate) {
        this.lastServiceDate = lastServiceDate;
    }
    public LocalDate getNextServiceDate() {
        return nextServiceDate;
    }
    public void setNextServiceDate(LocalDate nextServiceDate) {
        this.nextServiceDate = nextServiceDate;
    }
    public LocalDate getInsuranceExpiryDate() {
        return insuranceExpiryDate;
    }
    public void setInsuranceExpiryDate(LocalDate insuranceExpiryDate) {
        this.insuranceExpiryDate = insuranceExpiryDate;
    }
    public LocalDate getInspectionExpiryDate() {
        return inspectionExpiryDate;
    }
    public void setInspectionExpiryDate(LocalDate inspectionExpiryDate) {
        this.inspectionExpiryDate = inspectionExpiryDate;
    }
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}