package com.declanhurneytransport.journey.entity;
import com.declanhurneytransport.passenger.entity.Passenger;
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
import java.util.UUID;
@Entity
@Table(
    name = "\"journeypassenger\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_journey_passenger",
            columnNames = {"\"journeyId\"", "\"passengerId\""}
        )
    }
)
public class JourneyPassenger {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"journeyId\"", nullable = false)
    private Journey journey;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"passengerId\"", nullable = false)
    private Passenger passenger;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"pickupStopId\"")
    private JourneyStop pickupStop;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"dropoffStopId\"")
    private JourneyStop dropoffStop;
    @Size(max = 20)
    @Column(name = "\"seatNumber\"", length = 20)
    private String seatNumber;
    @Column(name = "\"specialRequirements\"", columnDefinition = "TEXT")
    private String specialRequirements;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "journey_passenger_status"
    )
    private JourneyPassengerStatus status = JourneyPassengerStatus.BOOKED;
    protected JourneyPassenger() {
        // Required by JPA
    }
    public JourneyPassenger(Journey journey, Passenger passenger) {
        this.journey = journey;
        this.passenger = passenger;
        this.status = JourneyPassengerStatus.BOOKED;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = JourneyPassengerStatus.BOOKED;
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
    public Passenger getPassenger() {
        return passenger;
    }
    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }
    public JourneyStop getPickupStop() {
        return pickupStop;
    }
    public void setPickupStop(JourneyStop pickupStop) {
        this.pickupStop = pickupStop;
    }
    public JourneyStop getDropoffStop() {
        return dropoffStop;
    }
    public void setDropoffStop(JourneyStop dropoffStop) {
        this.dropoffStop = dropoffStop;
    }
    public String getSeatNumber() {
        return seatNumber;
    }
    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }
    public String getSpecialRequirements() {
        return specialRequirements;
    }
    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements = specialRequirements;
    }
    public JourneyPassengerStatus getStatus() {
        return status;
    }
    public void setStatus(JourneyPassengerStatus status) {
        this.status = status;
    }
}