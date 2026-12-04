package com.declanhurneytransport.vehicleavailability.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.CheckConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.declanhurneytransport.vehicle.entity.Vehicle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "\"vehicleavailability\"", check = {
		@CheckConstraint(name = "chk_vehicle_availability_dates", constraint = "\"endDateTime\" > \"startDateTime\"") }, indexes = {
				@Index(name = "idx_vehicle_availability_vehicle_id", columnList = "\"vehicleId\""),
				@Index(name = "idx_vehicle_availability_start_datetime", columnList = "\"startDateTime\""),
				@Index(name = "idx_vehicle_availability_end_datetime", columnList = "\"endDateTime\""),
				@Index(name = "idx_vehicle_availability_status", columnList = "status") })
public class VehicleAvailability {
	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;
	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "\"vehicleId\"", nullable = false, foreignKey = @ForeignKey(name = "fk_vehicle_availability_vehicle"))
	private Vehicle vehicle;
	@NotNull
	@Column(name = "\"startDateTime\"", nullable = false)
	private LocalDateTime startDateTime;
	@NotNull
	@Column(name = "\"endDateTime\"", nullable = false)
	private LocalDateTime endDateTime;
	@NotNull
	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.NAMED_ENUM)
	@Column(name = "status", nullable = false, columnDefinition = "vehicle_availability_status")
	private VehicleAvailabilityStatus status;
	@Column(name = "reason", columnDefinition = "TEXT")
	private String reason;

	protected VehicleAvailability() {
		// Required by JPA
	}

	public VehicleAvailability(Vehicle vehicle, LocalDateTime startDateTime, LocalDateTime endDateTime,
			VehicleAvailabilityStatus status) {
		this.vehicle = vehicle;
		this.startDateTime = startDateTime;
		this.endDateTime = endDateTime;
		this.status = status;
	}

	@PrePersist
	protected void onCreate() {
		if (id == null) {
			id = UUID.randomUUID();
		}
	}

	/**
	 * Returns true if the configured date range is valid. The end must be strictly
	 * after the start.
	 */
	public boolean hasValidDateRange() {
		return startDateTime != null && endDateTime != null && endDateTime.isAfter(startDateTime);
	}

	/**
	 * Returns true if this record represents an available vehicle.
	 */
	public boolean isAvailable() {
		return status == VehicleAvailabilityStatus.AVAILABLE;
	}

	/**
	 * Returns true if this record represents a maintenance period.
	 */
	public boolean isInMaintenance() {
		return status == VehicleAvailabilityStatus.MAINTENANCE;
	}

	/**
	 * Returns true if this record represents a vehicle that is out of service.
	 */
	public boolean isOutOfService() {
		return status == VehicleAvailabilityStatus.OUT_OF_SERVICE;
	}

	/**
	 * Checks whether the supplied time falls within this period. The start is
	 * inclusive and the end is exclusive.
	 */
	public boolean contains(LocalDateTime dateTime) {
		return dateTime != null && startDateTime != null && endDateTime != null && !dateTime.isBefore(startDateTime)
				&& dateTime.isBefore(endDateTime);
	}

	/**
	 * Checks whether this availability period overlaps another period.
	 */
	public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
		if (otherStart == null || otherEnd == null || startDateTime == null || endDateTime == null
				|| !otherEnd.isAfter(otherStart)) {
			return false;
		}
		return startDateTime.isBefore(otherEnd) && endDateTime.isAfter(otherStart);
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

	public LocalDateTime getStartDateTime() {
		return startDateTime;
	}

	public void setStartDateTime(LocalDateTime startDateTime) {
		this.startDateTime = startDateTime;
	}

	public LocalDateTime getEndDateTime() {
		return endDateTime;
	}

	public void setEndDateTime(LocalDateTime endDateTime) {
		this.endDateTime = endDateTime;
	}

	public VehicleAvailabilityStatus getStatus() {
		return status;
	}

	public void setStatus(VehicleAvailabilityStatus status) {
		this.status = status;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}
}