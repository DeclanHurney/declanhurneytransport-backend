package com.declanhurneytransport.journey.entity;
import com.declanhurneytransport.booking.entity.Booking;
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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(
    name = "\"journey\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_journey_booking_number",
            columnNames = {"\"bookingId\"", "\"journeyNumber\""}
        )
    }
)
public class Journey {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"bookingId\"", nullable = false)
    private Booking booking;
    @NotNull
    @Positive
    @Column(name = "\"journeyNumber\"", nullable = false)
    private Integer journeyNumber;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "\"journeyType\"", nullable = false, columnDefinition = "journey_type")
    private JourneyType journeyType;
    @NotNull
    @Column(name = "\"scheduledStart\"", nullable = false)
    private LocalDateTime scheduledStart;
    @Column(name = "\"scheduledEnd\"")
    private LocalDateTime scheduledEnd;
    @Column(name = "\"actualStart\"")
    private LocalDateTime actualStart;
    @Column(name = "\"actualEnd\"")
    private LocalDateTime actualEnd;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "journey_status")
    private JourneyStatus status = JourneyStatus.SCHEDULED;
    @NotNull
    @PositiveOrZero
    @Column(name = "\"passengerCount\"", nullable = false)
    private Integer passengerCount = 0;
    @DecimalMin("0.00")
    @Column(name = "\"distanceKm\"", precision = 10, scale = 2)
    private BigDecimal distanceKm;
    @PositiveOrZero
    @Column(name = "\"durationMinutes\"")
    private Integer durationMinutes;
    @Column(name = "\"specialInstructions\"", columnDefinition = "TEXT")
    private String specialInstructions;
    @Column(name = "\"driverNotes\"", columnDefinition = "TEXT")
    private String driverNotes;
    protected Journey() {
        // Required by JPA
    }
    public Journey(
            Booking booking,
            Integer journeyNumber,
            JourneyType journeyType,
            LocalDateTime scheduledStart
    ) {
        this.booking = booking;
        this.journeyNumber = journeyNumber;
        this.journeyType = journeyType;
        this.scheduledStart = scheduledStart;
        this.status = JourneyStatus.SCHEDULED;
        this.passengerCount = 0;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = JourneyStatus.SCHEDULED;
        }
        if (passengerCount == null) {
            passengerCount = 0;
        }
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
    public Integer getJourneyNumber() {
        return journeyNumber;
    }
    public void setJourneyNumber(Integer journeyNumber) {
        this.journeyNumber = journeyNumber;
    }
    public JourneyType getJourneyType() {
        return journeyType;
    }
    public void setJourneyType(JourneyType journeyType) {
        this.journeyType = journeyType;
    }
    public LocalDateTime getScheduledStart() {
        return scheduledStart;
    }
    public void setScheduledStart(LocalDateTime scheduledStart) {
        this.scheduledStart = scheduledStart;
    }
    public LocalDateTime getScheduledEnd() {
        return scheduledEnd;
    }
    public void setScheduledEnd(LocalDateTime scheduledEnd) {
        this.scheduledEnd = scheduledEnd;
    }
    public LocalDateTime getActualStart() {
        return actualStart;
    }
    public void setActualStart(LocalDateTime actualStart) {
        this.actualStart = actualStart;
    }
    public LocalDateTime getActualEnd() {
        return actualEnd;
    }
    public void setActualEnd(LocalDateTime actualEnd) {
        this.actualEnd = actualEnd;
    }
    public JourneyStatus getStatus() {
        return status;
    }
    public void setStatus(JourneyStatus status) {
        this.status = status;
    }
    public Integer getPassengerCount() {
        return passengerCount;
    }
    public void setPassengerCount(Integer passengerCount) {
        this.passengerCount = passengerCount;
    }
    public BigDecimal getDistanceKm() {
        return distanceKm;
    }
    public void setDistanceKm(BigDecimal distanceKm) {
        this.distanceKm = distanceKm;
    }
    public Integer getDurationMinutes() {
        return durationMinutes;
    }
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    public String getSpecialInstructions() {
        return specialInstructions;
    }
    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
    public String getDriverNotes() {
        return driverNotes;
    }
    public void setDriverNotes(String driverNotes) {
        this.driverNotes = driverNotes;
    }
}