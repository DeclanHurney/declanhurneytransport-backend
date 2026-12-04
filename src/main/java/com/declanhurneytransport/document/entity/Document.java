package com.declanhurneytransport.document.entity;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.declanhurneytransport.booking.entity.Booking;
import com.declanhurneytransport.customer.entity.Customer;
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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
@Entity
@Table(
    name = "\"document\"",
    indexes = {
        @Index(
            name = "idx_document_document_type",
            columnList = "\"documentType\""
        ),
        @Index(
            name = "idx_document_document_number",
            columnList = "\"documentNumber\""
        ),
        @Index(
            name = "idx_document_booking_id",
            columnList = "\"bookingId\""
        ),
        @Index(
            name = "idx_document_customer_id",
            columnList = "\"customerId\""
        ),
        @Index(
            name = "idx_document_created_at",
            columnList = "\"createdAt\""
        )
    },
    check = {
        @CheckConstraint(
            name = "chk_document_version",
            constraint = "version > 0"
        )
    }
)
public class Document {
    @Id
    @Column(
        name = "id",
        nullable = false,
        updatable = false
    )
    private UUID id;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"documentType\"",
        nullable = false,
        columnDefinition = "document_type"
    )
    private DocumentType documentType;
    @Size(max = 100)
    @Column(name = "\"documentNumber\"", length = 100)
    private String documentNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "\"bookingId\"",
        foreignKey = @ForeignKey(name = "fk_document_booking")
    )
    private Booking booking;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "\"customerId\"",
        foreignKey = @ForeignKey(name = "fk_document_customer")
    )
    private Customer customer;
    @NotBlank
    @Size(max = 255)
    @Column(
        name = "\"fileName\"",
        nullable = false,
        length = 255
    )
    private String fileName;
    @NotBlank
    @Size(max = 100)
    @Column(
        name = "\"mimeType\"",
        nullable = false,
        length = 100
    )
    private String mimeType;
    @NotBlank
    @Size(max = 500)
    @Column(
        name = "\"storageLocation\"",
        nullable = false,
        length = 500
    )
    private String storageLocation;
    @NotNull
    @Min(1)
    @Column(
        name = "version",
        nullable = false
    )
    private Integer version = 1;
    @NotNull
    @Column(
        name = "\"createdAt\"",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;
    protected Document() {
        // Required by JPA.
    }
    public Document(
        DocumentType documentType,
        String fileName,
        String mimeType,
        String storageLocation
    ) {
        this.documentType = Objects.requireNonNull(
            documentType,
            "Document type must not be null"
        );
        this.fileName = Objects.requireNonNull(
            fileName,
            "File name must not be null"
        );
        this.mimeType = Objects.requireNonNull(
            mimeType,
            "MIME type must not be null"
        );
        this.storageLocation = Objects.requireNonNull(
            storageLocation,
            "Storage location must not be null"
        );
        this.version = 1;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (version == null) {
            version = 1;
        }
    }
    public void incrementVersion() {
        if (version == null || version < 1) {
            throw new IllegalStateException(
                "Document version must be at least 1"
            );
        }
        version = Math.addExact(version, 1);
    }
    public boolean hasBooking() {
        return booking != null;
    }
    public boolean hasCustomer() {
        return customer != null;
    }
    public boolean hasBusinessReference() {
        return documentNumber != null
            && !documentNumber.isBlank();
    }
    public boolean isAssociatedWithBooking(UUID bookingId) {
        return booking != null
            && bookingId != null
            && bookingId.equals(booking.getId());
    }
    public boolean isAssociatedWithCustomer(UUID customerId) {
        return customer != null
            && customerId != null
            && customerId.equals(customer.getId());
    }
    public UUID getId() {
        return id;
    }
    public DocumentType getDocumentType() {
        return documentType;
    }
    public void setDocumentType(DocumentType documentType) {
        this.documentType = Objects.requireNonNull(
            documentType,
            "Document type must not be null"
        );
    }
    public String getDocumentNumber() {
        return documentNumber;
    }
    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }
    public Booking getBooking() {
        return booking;
    }
    public void setBooking(Booking booking) {
        this.booking = booking;
    }
    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    public String getFileName() {
        return fileName;
    }
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    public String getMimeType() {
        return mimeType;
    }
    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }
    public String getStorageLocation() {
        return storageLocation;
    }
    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }
    public Integer getVersion() {
        return version;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Document other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}