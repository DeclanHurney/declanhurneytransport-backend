package com.declanhurneytransport.driveravailability.entity;

import com.declanhurneytransport.driver.entity.Driver;
import jakarta.persistence.CheckConstraint;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "\"driveravailability\"", check = {
		@CheckConstraint(name = "chk_driver_availability_dates", constraint = "\"endDateTime\" > \"startDateTime\"") }, indexes = {
				@Index(name = "idx_driver_availability_driver_id", columnList = "\"driverId\""),
				@Index(name = "idx_driver_availability_start_datetime", columnList = "\"startDateTime\""),
				@Index(name = "idx_driver_availability_end_datetime", columnList = "\"endDateTime\""),
				@Index(name = "idx_driver_availability_status", columnList = "status") })
public class DriverAvailability {
	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;
	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "\"driverId\"", nullable = false, foreignKey = @ForeignKey(name = "fk_driver_availability_driver"))
	private Driver driver;
	@NotNull
	@Column(name = "\"startDateTime\"", nullable = false)
	private LocalDateTime startDateTime;
	@NotNull
	@Column(name = "\"endDateTime\"", nullable = false)
	private LocalDateTime endDateTime;
	@NotNull
	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.NAMED_ENUM)
	@Column(name = "status", nullable = false, columnDefinition = "driver_availability_status")
	private DriverAvailabilityStatus status;
	@Column(name = "reason", columnDefinition = "TEXT")
	private String reason;

	protected DriverAvailability() {
		// Required by JPA
	}

	public DriverAvailability(Driver driver, LocalDateTime startDateTime, LocalDateTime endDateTime,
			DriverAvailabilityStatus status) {
		this.driver = driver;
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
	 * Checks that the end date/time is strictly after the start.
	 */
	public boolean hasValidDateRange() {
		return startDateTime != null && endDateTime != null && endDateTime.isAfter(startDateTime);
	}

	/**
	 * Returns true if this record indicates that the driver is available.
	 */
	public boolean isAvailable() {
		return status == DriverAvailabilityStatus.AVAILABLE;
	}

	/**
	 * Returns true if this record indicates that the driver is on leave.
	 */
	public boolean isOnLeave() {
		return status == DriverAvailabilityStatus.ON_LEAVE;
	}

	/**
	 * Returns true if this record indicates that the driver is sick.
	 */
	public boolean isSick() {
		return status == DriverAvailabilityStatus.SICK;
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

	public Driver getDriver() {
		return driver;
	}

	public void setDriver(Driver driver) {
		this.driver = driver;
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

	public DriverAvailabilityStatus getStatus() {
		return status;
	}

	public void setStatus(DriverAvailabilityStatus status) {
		this.status = status;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}
}