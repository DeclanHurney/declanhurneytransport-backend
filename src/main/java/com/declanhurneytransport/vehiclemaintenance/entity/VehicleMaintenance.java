package com.declanhurneytransport.vehiclemaintenance.entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.declanhurneytransport.vehicle.entity.Vehicle;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
@Entity
@Table(
    name = "\"vehiclemaintenance\"",
    indexes = {
        @Index(
            name = "idx_vehicle_maintenance_vehicle_id",
            columnList = "\"vehicleId\""
        ),
        @Index(
            name = "idx_vehicle_maintenance_type",
            columnList = "\"maintenanceType\""
        ),
        @Index(
            name = "idx_vehicle_maintenance_scheduled_date",
            columnList = "\"scheduledDate\""
        ),
        @Index(
            name = "idx_vehicle_maintenance_status",
            columnList = "status"
        ),
        @Index(
            name = "idx_vehicle_maintenance_next_due_date",
            columnList = "\"nextDueDate\""
        )
    },
    uniqueConstraints = {},
    check = {
        @CheckConstraint(
            name = "chk_vehicle_maintenance_odometer",
            constraint = "odometer IS NULL OR odometer >= 0"
        ),
        @CheckConstraint(
            name = "chk_vehicle_maintenance_cost",
            constraint = "cost IS NULL OR cost >= 0"
        ),
        @CheckConstraint(
            name = "chk_vehicle_maintenance_completed_date",
            constraint = "\"completedDate\" IS NULL OR \"completedDate\" >= \"scheduledDate\""
        ),
        @CheckConstraint(
            name = "chk_vehicle_maintenance_next_due_date",
            constraint = "\"nextDueDate\" IS NULL OR \"nextDueDate\" >= \"scheduledDate\""
        )
    }
)
public class VehicleMaintenance {
    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"vehicleId\"",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_vehicle_maintenance_vehicle")
    )
    private Vehicle vehicle;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"maintenanceType\"",
        nullable = false,
        columnDefinition = "vehicle_maintenance_type"
    )
    private VehicleMaintenanceType maintenanceType;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @NotNull
    @Column(name = "\"scheduledDate\"", nullable = false)
    private LocalDate scheduledDate;
    @Column(name = "\"completedDate\"")
    private LocalDate completedDate;
    @DecimalMin(value = "0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "odometer", precision = 12, scale = 2)
    private BigDecimal odometer;
    @DecimalMin(value = "0.00")
    @Digits(integer = 16, fraction = 2)
    @Column(name = "cost", precision = 18, scale = 2)
    private BigDecimal cost;
    @Size(max = 255)
    @Column(name = "supplier", length = 255)
    private String supplier;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "vehicle_maintenance_status"
    )
    private VehicleMaintenanceStatus status = VehicleMaintenanceStatus.SCHEDULED;
    @Column(name = "\"nextDueDate\"")
    private LocalDate nextDueDate;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    protected VehicleMaintenance() {
        // Required by JPA.
    }
    public VehicleMaintenance(
        Vehicle vehicle,
        VehicleMaintenanceType maintenanceType,
        LocalDate scheduledDate
    ) {
        this.vehicle = Objects.requireNonNull(vehicle, "Vehicle must not be null");
        this.maintenanceType = Objects.requireNonNull(
            maintenanceType,
            "Maintenance type must not be null"
        );
        this.scheduledDate = Objects.requireNonNull(
            scheduledDate,
            "Scheduled date must not be null"
        );
        this.status = VehicleMaintenanceStatus.SCHEDULED;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = VehicleMaintenanceStatus.SCHEDULED;
        }
    }
    /**
     * Checks whether the odometer reading is null or non-negative.
     */
    public boolean hasValidOdometer() {
        return odometer == null || odometer.compareTo(BigDecimal.ZERO) >= 0;
    }
    /**
     * Checks whether the cost is null or non-negative.
     */
    public boolean hasValidCost() {
        return cost == null || cost.compareTo(BigDecimal.ZERO) >= 0;
    }
    /**
     * Checks whether the completion date is absent or not before
     * the scheduled date.
     */
    public boolean hasValidCompletedDate() {
        return completedDate == null
            || (scheduledDate != null
                && !completedDate.isBefore(scheduledDate));
    }
    /**
     * Checks whether the next due date is absent or not before
     * the scheduled date.
     */
    public boolean hasValidNextDueDate() {
        return nextDueDate == null
            || (scheduledDate != null
                && !nextDueDate.isBefore(scheduledDate));
    }
    /**
     * Checks all validation rules represented by the database constraints.
     */
    public boolean isValid() {
        return vehicle != null
            && maintenanceType != null
            && scheduledDate != null
            && status != null
            && hasValidOdometer()
            && hasValidCost()
            && hasValidCompletedDate()
            && hasValidNextDueDate();
    }
    public boolean isScheduled() {
        return status == VehicleMaintenanceStatus.SCHEDULED;
    }
    public boolean isInProgress() {
        return status == VehicleMaintenanceStatus.IN_PROGRESS;
    }
    public boolean isCompleted() {
        return status == VehicleMaintenanceStatus.COMPLETED;
    }
    public boolean isCancelled() {
        return status == VehicleMaintenanceStatus.CANCELLED;
    }
    public void markInProgress() {
        this.status = VehicleMaintenanceStatus.IN_PROGRESS;
    }
    public void markCompleted(LocalDate completedDate) {
        Objects.requireNonNull(completedDate, "Completed date must not be null");
        if (scheduledDate != null && completedDate.isBefore(scheduledDate)) {
            throw new IllegalArgumentException(
                "Completed date cannot be before scheduled date"
            );
        }
        this.completedDate = completedDate;
        this.status = VehicleMaintenanceStatus.COMPLETED;
    }
    public void cancel() {
        this.status = VehicleMaintenanceStatus.CANCELLED;
    }
    public UUID getId() {
        return id;
    }
    public Vehicle getVehicle() {
        return vehicle;
    }
    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }
    public VehicleMaintenanceType getMaintenanceType() {
        return maintenanceType;
    }
    public void setMaintenanceType(VehicleMaintenanceType maintenanceType) {
        this.maintenanceType = maintenanceType;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public LocalDate getScheduledDate() {
        return scheduledDate;
    }
    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }
    public LocalDate getCompletedDate() {
        return completedDate;
    }
    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }
    public BigDecimal getOdometer() {
        return odometer;
    }
    public void setOdometer(BigDecimal odometer) {
        this.odometer = odometer;
    }
    public BigDecimal getCost() {
        return cost;
    }
    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }
    public String getSupplier() {
        return supplier;
    }
    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }
    public VehicleMaintenanceStatus getStatus() {
        return status;
    }
    public void setStatus(VehicleMaintenanceStatus status) {
        this.status = status;
    }
    public LocalDate getNextDueDate() {
        return nextDueDate;
    }
    public void setNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}