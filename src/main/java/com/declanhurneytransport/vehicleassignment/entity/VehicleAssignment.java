package com.declanhurneytransport.vehicleassignment.entity;
import com.declanhurneytransport.journey.entity.Journey;
import com.declanhurneytransport.vehicle.entity.Vehicle;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(
    name = "\"vehicleassignment\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_vehicle_assignment_journey_vehicle",
            columnNames = {"\"journeyId\"", "\"vehicleId\""}
        )
    }
)
public class VehicleAssignment {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"journeyId\"", nullable = false)
    private Journey journey;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"vehicleId\"", nullable = false)
    private Vehicle vehicle;
    @NotNull
    @Column(name = "\"assignedAt\"", nullable = false)
    private LocalDateTime assignedAt;
    @Size(max = 255)
    @Column(name = "\"assignedBy\"", length = 255)
    private String assignedBy;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "vehicle_assignment_status"
    )
    private VehicleAssignmentStatus status = VehicleAssignmentStatus.ASSIGNED;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    protected VehicleAssignment() {
        // Required by JPA
    }
    public VehicleAssignment(Journey journey, Vehicle vehicle) {
        this.journey = journey;
        this.vehicle = vehicle;
        this.status = VehicleAssignmentStatus.ASSIGNED;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (assignedAt == null) {
            assignedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = VehicleAssignmentStatus.ASSIGNED;
        }
    }
    public UUID getId() {
        return id;
    }
    public Journey getJourney() {
        return journey;
    }
    public void setJourney(Journey journey) {
        this.journey = journey;
    }
    public Vehicle getVehicle() {
        return vehicle;
    }
    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }
    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
    public String getAssignedBy() {
        return assignedBy;
    }
    public void setAssignedBy(String assignedBy) {
        this.assignedBy = assignedBy;
    }
    public VehicleAssignmentStatus getStatus() {
        return status;
    }
    public void setStatus(VehicleAssignmentStatus status) {
        this.status = status;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}