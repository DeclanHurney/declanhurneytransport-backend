package com.declanhurneytransport.cancellation.entity;

import com.declanhurneytransport.booking.entity.Booking;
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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "\"cancellation\"", check = {
		@CheckConstraint(name = "chk_cancellation_refund_amount", constraint = "\"refundAmount\" >= 0"),
		@CheckConstraint(name = "chk_cancellation_fee", constraint = "\"cancellationFee\" >= 0") }, indexes = {
				@Index(name = "idx_cancellation_booking_id", columnList = "\"bookingId\""),
				@Index(name = "idx_cancellation_cancelled_at", columnList = "\"cancelledAt\""),
				@Index(name = "idx_cancellation_cancelled_by", columnList = "\"cancelledBy\""),
				@Index(name = "idx_cancellation_type", columnList = "\"cancellationType\"") })
public class Cancellation {
	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;
	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "\"bookingId\"", nullable = false, foreignKey = @ForeignKey(name = "fk_cancellation_booking"))
	private Booking booking;
	@NotNull
	@Column(name = "\"cancelledAt\"", nullable = false)
	private LocalDateTime cancelledAt;
	@NotBlank
	@Size(max = 255)
	@Column(name = "\"cancelledBy\"", nullable = false, length = 255)
	private String cancelledBy;
	@Column(name = "reason", columnDefinition = "TEXT")
	private String reason;
	@NotNull
	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.NAMED_ENUM)
	@Column(name = "\"cancellationType\"", nullable = false, columnDefinition = "cancellation_type")
	private CancellationType cancellationType;
	@NotNull
	@DecimalMin(value = "0.00")
	@Digits(integer = 16, fraction = 2)
	@Column(name = "\"refundAmount\"", nullable = false, precision = 18, scale = 2)
	private BigDecimal refundAmount = BigDecimal.ZERO;
	@NotNull
	@DecimalMin(value = "0.00")
	@Digits(integer = 16, fraction = 2)
	@Column(name = "\"cancellationFee\"", nullable = false, precision = 18, scale = 2)
	private BigDecimal cancellationFee = BigDecimal.ZERO;
	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	protected Cancellation() {
		// Required by JPA
	}

	public Cancellation(Booking booking, String cancelledBy, CancellationType cancellationType) {
		this.booking = booking;
		this.cancelledBy = cancelledBy;
		this.cancellationType = cancellationType;
		this.refundAmount = BigDecimal.ZERO;
		this.cancellationFee = BigDecimal.ZERO;
	}

	@PrePersist
	protected void onCreate() {
		if (id == null) {
			id = UUID.randomUUID();
		}
		if (cancelledAt == null) {
			cancelledAt = LocalDateTime.now();
		}
		if (refundAmount == null) {
			refundAmount = BigDecimal.ZERO;
		}
		if (cancellationFee == null) {
			cancellationFee = BigDecimal.ZERO;
		}
	}

	/**
	 * Returns the net financial adjustment resulting from the cancellation.
	 *
	 * Positive means a net refund; negative means a net fee.
	 */
	public BigDecimal getNetRefundAmount() {
		return refundAmount.subtract(cancellationFee);
	}

	/**
	 * Returns true when the cancellation has a positive refund amount.
	 */
	public boolean hasRefund() {
		return refundAmount.compareTo(BigDecimal.ZERO) > 0;
	}

	/**
	 * Returns true when a cancellation fee has been applied.
	 */
	public boolean hasCancellationFee() {
		return cancellationFee.compareTo(BigDecimal.ZERO) > 0;
	}

	public UUID getId() {
		return id;
	}

	public Booking getBooking() {
		return booking;
	}

	public void setBooking(Booking booking) {
		this.booking = booking;
	}

	public LocalDateTime getCancelledAt() {
		return cancelledAt;
	}

	public void setCancelledAt(LocalDateTime cancelledAt) {
		this.cancelledAt = cancelledAt;
	}

	public String getCancelledBy() {
		return cancelledBy;
	}

	public void setCancelledBy(String cancelledBy) {
		this.cancelledBy = cancelledBy;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public CancellationType getCancellationType() {
		return cancellationType;
	}

	public void setCancellationType(CancellationType cancellationType) {
		this.cancellationType = cancellationType;
	}

	public BigDecimal getRefundAmount() {
		return refundAmount;
	}

	public void setRefundAmount(BigDecimal refundAmount) {
		this.refundAmount = refundAmount;
	}

	public BigDecimal getCancellationFee() {
		return cancellationFee;
	}

	public void setCancellationFee(BigDecimal cancellationFee) {
		this.cancellationFee = cancellationFee;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}
}