package com.declanhurneytransport.journey.entity;
import com.declanhurneytransport.location.entity.Location;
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
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(
    name = "\"journeytype\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_journey_type_sequence",
            columnNames = {"\"journeyId\"", "\"sequenceNumber\""}
        )
    }
)
public class JourneyStop {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"journeyId\"", nullable = false)
    private Journey journey;
    @NotNull
    @Positive
    @Column(name = "\"sequenceNumber\"", nullable = false)
    private Integer sequenceNumber;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"locationId\"", nullable = false)
    private Location location;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"stopType\"",
        nullable = false,
        columnDefinition = "journey_stop_type"
    )
    private JourneyStopType stopType;
    @Column(name = "\"scheduledArrival\"")
    private LocalDateTime scheduledArrival;
    @Column(name = "\"scheduledDeparture\"")
    private LocalDateTime scheduledDeparture;
    @Column(name = "\"actualArrival\"")
    private LocalDateTime actualArrival;
    @Column(name = "\"actualDeparture\"")
    private LocalDateTime actualDeparture;
    @NotNull
    @PositiveOrZero
    @Column(name = "\"passengerCount\"", nullable = false)
    private Integer passengerCount = 0;
    @NotNull
    @PositiveOrZero
    @Column(name = "\"waitingTimeMinutes\"", nullable = false)
    private Integer waitingTimeMinutes = 0;
    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructions;
    protected JourneyStop() {
        // Required by JPA
    }
    public JourneyStop(
            Journey journey,
            Integer sequenceNumber,
            Location location,
            JourneyStopType stopType
    ) {
        this.journey = journey;
        this.sequenceNumber = sequenceNumber;
        this.location = location;
        this.stopType = stopType;
        this.passengerCount = 0;
        this.waitingTimeMinutes = 0;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (passengerCount == null) {
            passengerCount = 0;
        }
        if (waitingTimeMinutes == null) {
            waitingTimeMinutes = 0;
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
    public Integer getSequenceNumber() {
        return sequenceNumber;
    }
    public void setSequenceNumber(Integer sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }
    public Location getLocation() {
        return location;
    }
    public void setLocation(Location location) {
        this.location = location;
    }
    public JourneyStopType getStopType() {
        return stopType;
    }
    public void setStopType(JourneyStopType stopType) {
        this.stopType = stopType;
    }
    public LocalDateTime getScheduledArrival() {
        return scheduledArrival;
    }
    public void setScheduledArrival(LocalDateTime scheduledArrival) {
        this.scheduledArrival = scheduledArrival;
    }
    public LocalDateTime getScheduledDeparture() {
        return scheduledDeparture;
    }
    public void setScheduledDeparture(LocalDateTime scheduledDeparture) {
        this.scheduledDeparture = scheduledDeparture;
    }
    public LocalDateTime getActualArrival() {
        return actualArrival;
    }
    public void setActualArrival(LocalDateTime actualArrival) {
        this.actualArrival = actualArrival;
    }
    public LocalDateTime getActualDeparture() {
        return actualDeparture;
    }
    public void setActualDeparture(LocalDateTime actualDeparture) {
        this.actualDeparture = actualDeparture;
    }
    public Integer getPassengerCount() {
        return passengerCount;
    }
    public void setPassengerCount(Integer passengerCount) {
        this.passengerCount = passengerCount;
    }
    public Integer getWaitingTimeMinutes() {
        return waitingTimeMinutes;
    }
    public void setWaitingTimeMinutes(Integer waitingTimeMinutes) {
        this.waitingTimeMinutes = waitingTimeMinutes;
    }
    public String getInstructions() {
        return instructions;
    }
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
}