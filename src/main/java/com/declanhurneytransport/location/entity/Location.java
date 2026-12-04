package com.declanhurneytransport.location.entity;
import com.declanhurneytransport.address.entity.Address;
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
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.util.UUID;
@Entity
@Table(name = "\"location\"")
public class Location {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"locationType\"",
        nullable = false,
        columnDefinition = "location_type"
    )
    private LocationType locationType;
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(
        name = "\"addressId\"",
        referencedColumnName = "id",
        foreignKey = @ForeignKey(name = "fk_location_address")
    )
    private Address address;
    @DecimalMin("-90.000000")
    @DecimalMax("90.000000")
    @Column(name = "latitude", precision = 9, scale = 6)
    private BigDecimal latitude;
    @DecimalMin("-180.000000")
    @DecimalMax("180.000000")
    @Column(name = "longitude", precision = 9, scale = 6)
    private BigDecimal longitude;
    @Size(max = 255)
    @Column(name = "\"placeId\"", length = 255)
    private String placeId;
    @Size(max = 10)
    @Column(name = "\"airportCode\"", length = 10)
    private String airportCode;
    @Size(max = 50)
    @Column(name = "terminal", length = 50)
    private String terminal;
    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructions;
    @Size(max = 100)
    @Column(name = "timezone", length = 100)
    private String timezone;
    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active = true;
    protected Location() {
        // Required by JPA.
    }
    public Location(String name, LocationType locationType) {
        this.name = name;
        this.locationType = locationType;
        this.active = true;
    }
    @PrePersist
	public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (active == null) {
            active = true;
        }
    }
    public UUID getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public LocationType getLocationType() {
        return locationType;
    }
    public void setLocationType(LocationType locationType) {
        this.locationType = locationType;
    }
    public Address getAddress() {
        return address;
    }
    public void setAddress(Address address) {
        this.address = address;
    }
    public BigDecimal getLatitude() {
        return latitude;
    }
    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }
    public BigDecimal getLongitude() {
        return longitude;
    }
    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }
    public String getPlaceId() {
        return placeId;
    }
    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }
    public String getAirportCode() {
        return airportCode;
    }
    public void setAirportCode(String airportCode) {
        this.airportCode = airportCode;
    }
    public String getTerminal() {
        return terminal;
    }
    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }
    public String getInstructions() {
        return instructions;
    }
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
    public String getTimezone() {
        return timezone;
    }
    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
}