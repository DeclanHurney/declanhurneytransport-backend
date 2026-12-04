package com.declanhurneytransport.driverdocument.entity;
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
    name = "\"driverdocument\"",
    indexes = {
        @Index(
            name = "idx_driver_document_driver_id",
            columnList = "\"driverId\""
        ),
        @Index(
            name = "idx_driver_document_type",
            columnList = "\"documentType\""
        ),
        @Index(
            name = "idx_driver_document_expiry_date",
            columnList = "\"expiryDate\""
        ),
        @Index(
            name = "idx_driver_document_status",
            columnList = "status"
        )
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_driver_document_number",
            columnNames = {"\"driverId\"", "\"documentNumber\""}
        )
    },
    check = {
        @CheckConstraint(
            name = "chk_driver_document_dates",
            constraint = "\"expiryDate\" IS NULL OR \"issueDate\" IS NULL OR \"expiryDate\" >= \"issueDate\""
        )
    }
)
public class DriverDocument {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"driverId\"",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_driver_document_driver")
    )
    private Driver driver;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"documentType\"",
        nullable = false,
        columnDefinition = "driver_document_type"
    )
    private DriverDocumentType documentType;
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
        columnDefinition = "driver_document_status"
    )
    private DriverDocumentStatus status = DriverDocumentStatus.VALID;
    @Size(max = 255)
    @Column(name = "\"documentReference\"", length = 255)
    private String documentReference;
    protected DriverDocument() {
        // Required by JPA.
    }
    public DriverDocument(
        Driver driver,
        DriverDocumentType documentType,
        String documentNumber
    ) {
        this.driver = Objects.requireNonNull(
            driver,
            "Driver must not be null"
        );
        this.documentType = Objects.requireNonNull(
            documentType,
            "Document type must not be null"
        );
        setDocumentNumber(documentNumber);
        this.status = DriverDocumentStatus.VALID;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = DriverDocumentStatus.VALID;
        }
    }
    /**
     * Checks that the expiry date is absent, the issue date is absent,
     * or the expiry date is not before the issue date.
     */
    public boolean hasValidDates() {
        return expiryDate == null
            || issueDate == null
            || !expiryDate.isBefore(issueDate);
    }
    /**
     * Returns true when an expiry date exists and is before the given date.
     */
    public boolean isExpiredOn(LocalDate date) {
        Objects.requireNonNull(date, "Date must not be null");
        return expiryDate != null && expiryDate.isBefore(date);
    }
    /**
     * Returns true when the document has an expiry date on or before
     * the given date.
     */
    public boolean expiresOnOrBefore(LocalDate date) {
        Objects.requireNonNull(date, "Date must not be null");
        return expiryDate != null && !expiryDate.isAfter(date);
    }
    public boolean isValid() {
        return driver != null
            && documentType != null
            && documentNumber != null
            && !documentNumber.isBlank()
            && documentNumber.length() <= 100
            && status != null
            && hasValidDates();
    }
    public boolean isCurrentlyValid(LocalDate date) {
        Objects.requireNonNull(date, "Date must not be null");
        return status == DriverDocumentStatus.VALID
            && (expiryDate == null || !expiryDate.isBefore(date));
    }
    public void markExpired() {
        this.status = DriverDocumentStatus.EXPIRED;
    }
    public void markSuspended() {
        this.status = DriverDocumentStatus.SUSPENDED;
    }
    public void markCancelled() {
        this.status = DriverDocumentStatus.CANCELLED;
    }
    public void markPending() {
        this.status = DriverDocumentStatus.PENDING;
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
    public DriverDocumentType getDocumentType() {
        return documentType;
    }
    public void setDocumentType(DriverDocumentType documentType) {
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
    public DriverDocumentStatus getStatus() {
        return status;
    }
    public void setStatus(DriverDocumentStatus status) {
        this.status = status;
    }
    public String getDocumentReference() {
        return documentReference;
    }
    public void setDocumentReference(String documentReference) {
        this.documentReference = documentReference;
    }
}