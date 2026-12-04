package com.declanhurneytransport.driverassignment.entity;
import com.declanhurneytransport.driver.entity.Driver;
import com.declanhurneytransport.journey.entity.Journey;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(
    name = "\"driverassignment\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_driver_assignment_journey_driver_role",
            columnNames = {
                "\"journeyId\"",
                "\"driverId\"",
                "role"
            }
        )
    }
)
public class DriverAssignment {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"journeyId\"", nullable = false)
    private Journey journey;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"driverId\"", nullable = false)
    private Driver driver;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "role",
        nullable = false,
        columnDefinition = "driver_assignment_role"
    )
    private DriverAssignmentRole role = DriverAssignmentRole.PRIMARY_DRIVER;
    @NotNull
    @Column(name = "\"assignedAt\"", nullable = false)
    private LocalDateTime assignedAt;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "driver_assignment_status"
    )
    private DriverAssignmentStatus status = DriverAssignmentStatus.ASSIGNED;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    protected DriverAssignment() {
        // Required by JPA
    }
    public DriverAssignment(Journey journey, Driver driver) {
        this.journey = journey;
        this.driver = driver;
        this.role = DriverAssignmentRole.PRIMARY_DRIVER;
        this.status = DriverAssignmentStatus.ASSIGNED;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (assignedAt == null) {
            assignedAt = LocalDateTime.now();
        }
        if (role == null) {
            role = DriverAssignmentRole.PRIMARY_DRIVER;
        }
        if (status == null) {
            status = DriverAssignmentStatus.ASSIGNED;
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
    public Driver getDriver() {
        return driver;
    }
    public void setDriver(Driver driver) {
        this.driver = driver;
    }
    public DriverAssignmentRole getRole() {
        return role;
    }
    public void setRole(DriverAssignmentRole role) {
        this.role = role;
    }
    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
    public DriverAssignmentStatus getStatus() {
        return status;
    }
    public void setStatus(DriverAssignmentStatus status) {
        this.status = status;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}