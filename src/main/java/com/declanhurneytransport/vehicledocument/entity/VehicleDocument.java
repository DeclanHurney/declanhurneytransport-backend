package com.declanhurneytransport.vehicledocument.entity;
import com.declanhurneytransport.vehicle.entity.Vehicle;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
@Entity
@Table(
    name = "\"vehicledocument\"",
    indexes = {
        @Index(
            name = "idx_vehicle_document_vehicle_id",
            columnList = "\"vehicleId\""
        ),
        @Index(
            name = "idx_vehicle_document_type",
            columnList = "\"documentType\""
        ),
        @Index(
            name = "idx_vehicle_document_expiry_date",
            columnList = "\"expiryDate\""
        ),
        @Index(
            name = "idx_vehicle_document_status",
            columnList = "status"
        )
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_vehicle_document_number",
            columnNames = {"\"vehicleId\"", "\"documentNumber\""}
        )
    },
    check = {
        @CheckConstraint(
            name = "chk_vehicle_document_dates",
            constraint = "\"expiryDate\" IS NULL OR \"issueDate\" IS NULL OR \"expiryDate\" >= \"issueDate\""
        )
    }
)
public class VehicleDocument {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"vehicleId\"",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_vehicle_document_vehicle")
    )
    private Vehicle vehicle;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"documentType\"",
        nullable = false,
        columnDefinition = "vehicle_document_type"
    )
    private VehicleDocumentType documentType;
    @NotBlank
    @Size(max = 100)
    @Column(name = "\"documentNumber\"", nullable = false, length = 100)
    private String documentNumber;
    @Column(name = "\"issueDate\"")
    private LocalDate issueDate;
    @Column(name = "\"expiryDate\"")
    private LocalDate expiryDate;
    @Size(max = 255)
    @Column(name = "\"issuingAuthority\"", length = 255)
    private String issuingAuthority;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "vehicle_document_status"
    )
    private VehicleDocumentStatus status = VehicleDocumentStatus.VALID;
    @Size(max = 255)
    @Column(name = "\"documentReference\"", length = 255)
    private String documentReference;
    protected VehicleDocument() {
        // Required by JPA.
    }
    public VehicleDocument(
        Vehicle vehicle,
        VehicleDocumentType documentType,
        String documentNumber
    ) {
        this.vehicle = Objects.requireNonNull(
            vehicle,
            "Vehicle must not be null"
        );
        this.documentType = Objects.requireNonNull(
            documentType,
            "Document type must not be null"
        );
        setDocumentNumber(documentNumber);
        this.status = VehicleDocumentStatus.VALID;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = VehicleDocumentStatus.VALID;
        }
    }
    /**
     * Checks the database date constraint:
     * expiryDate must not precede issueDate when both are supplied.
     */
    public boolean hasValidDates() {
        return expiryDate == null
            || issueDate == null
            || !expiryDate.isBefore(issueDate);
    }
    /**
     * Returns true when the expiry date is before the supplied date.
     */
    public boolean isExpiredOn(LocalDate date) {
        Objects.requireNonNull(date, "Date must not be null");
        return expiryDate != null && expiryDate.isBefore(date);
    }
    /**
     * Returns true when the expiry date is on or before the supplied date.
     */
    public boolean expiresOnOrBefore(LocalDate date) {
        Objects.requireNonNull(date, "Date must not be null");
        return expiryDate != null && !expiryDate.isAfter(date);
    }
    /**
     * Checks whether the document's status and expiry date indicate
     * that it is currently valid on the supplied date.
     */
    public boolean isCurrentlyValid(LocalDate date) {
        Objects.requireNonNull(date, "Date must not be null");
        return status == VehicleDocumentStatus.VALID
            && (expiryDate == null || !expiryDate.isBefore(date));
    }
    /**
     * Checks required fields and the date constraint.
     */
    public boolean isValid() {
        return vehicle != null
            && documentType != null
            && documentNumber != null
            && !documentNumber.isBlank()
            && documentNumber.length() <= 100
            && status != null
            && hasValidDates();
    }
    public void markExpired() {
        this.status = VehicleDocumentStatus.EXPIRED;
    }
    public void markSuspended() {
        this.status = VehicleDocumentStatus.SUSPENDED;
    }
    public void markCancelled() {
        this.status = VehicleDocumentStatus.CANCELLED;
    }
    public void markPending() {
        this.status = VehicleDocumentStatus.PENDING;
    }
    public void markValid() {
        this.status = VehicleDocumentStatus.VALID;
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
    public VehicleDocumentType getDocumentType() {
        return documentType;
    }
    public void setDocumentType(VehicleDocumentType documentType) {
        this.documentType = documentType;
    }
    public String getDocumentNumber() {
        return documentNumber;
    }
    public void setDocumentNumber(String documentNumber) {
        if (documentNumber == null || documentNumber.isBlank()) {
            throw new IllegalArgumentException(
                "Document number must not be blank"
            );
        }
        if (documentNumber.length() > 100) {
            throw new IllegalArgumentException(
                "Document number must not exceed 100 characters"
            );
        }
        this.documentNumber = documentNumber;
    }
    public LocalDate getIssueDate() {
        return issueDate;
    }
    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
    public String getIssuingAuthority() {
        return issuingAuthority;
    }
    public void setIssuingAuthority(String issuingAuthority) {
        this.issuingAuthority = issuingAuthority;
    }
    public VehicleDocumentStatus getStatus() {
        return status;
    }
    public void setStatus(VehicleDocumentStatus status) {
        this.status = Objects.requireNonNull(
            status,
            "Status must not be null"
        );
    }
    public String getDocumentReference() {
        return documentReference;
    }
    public void setDocumentReference(String documentReference) {
        this.documentReference = documentReference;
    }
}