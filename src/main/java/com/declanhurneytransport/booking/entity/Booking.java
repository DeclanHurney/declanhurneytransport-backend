package com.declanhurneytransport.booking.entity;
import com.declanhurneytransport.contract.entity.Contract;
import com.declanhurneytransport.customer.entity.Customer;
import com.declanhurneytransport.customercontact.entity.CustomerContact;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(
    name = "\"booking\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_booking_number",
            columnNames = "\"bookingNumber\""
        )
    }
)
public class Booking {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(
        name = "\"bookingNumber\"",
        nullable = false,
        length = 50
    )
    private String bookingNumber;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"customerId\"",
        referencedColumnName = "id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_booking_customer")
    )
    private Customer customer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "\"contractId\"",
        referencedColumnName = "id",
        foreignKey = @ForeignKey(name = "fk_booking_contract")
    )
    private Contract contract;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "booking_status"
    )
    private BookingStatus status = BookingStatus.DRAFT;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"bookingSource\"",
        nullable = false,
        columnDefinition = "booking_source"
    )
    private BookingSource bookingSource;
    @NotNull
    @Column(
        name = "\"bookingDate\"",
        nullable = false,
        updatable = false
    )
    private LocalDateTime bookingDate;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "\"requestedByContactId\"",
        referencedColumnName = "id",
        foreignKey = @ForeignKey(name = "fk_booking_requested_by_contact")
    )
    private CustomerContact requestedByContact;
    @NotBlank
    @Pattern(regexp = "[A-Z]{3}")
    @Column(name = "currency", nullable = false, columnDefinition = "CHAR(3)")
    private String currency;
    @NotNull
    @DecimalMin("0.00")
    @Column(name = "subtotal", nullable = false, precision = 18, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;
    @NotNull
    @DecimalMin("0.00")
    @Column(
        name = "\"discountAmount\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal discountAmount = BigDecimal.ZERO;
    @NotNull
    @DecimalMin("0.00")
    @Column(name = "\"taxAmount\"", nullable = false, precision = 18, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;
    @NotNull
    @DecimalMin("0.00")
    @Column(name = "\"totalAmount\"", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
    @NotNull
    @DecimalMin("0.00")
    @Column(name = "\"amountPaid\"", nullable = false, precision = 18, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;
    @NotNull
    @DecimalMin("0.00")
    @Column(name = "\"amountDue\"", nullable = false, precision = 18, scale = 2)
    private BigDecimal amountDue = BigDecimal.ZERO;
    @Column(name = "\"specialInstructions\"", columnDefinition = "TEXT")
    private String specialInstructions;
    @Column(name = "\"internalNotes\"", columnDefinition = "TEXT")
    private String internalNotes;
    @NotNull
    @Column(
        name = "\"createdAt\"",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;
    @NotNull
    @Column(name = "\"updatedAt\"", nullable = false)
    private LocalDateTime updatedAt;
    protected Booking() {
        // Required by JPA.
    }
    public Booking(
        String bookingNumber,
        Customer customer,
        BookingSource bookingSource,
        String currency
    ) {
        this.bookingNumber = bookingNumber;
        this.customer = customer;
        this.bookingSource = bookingSource;
        this.currency = currency;
        this.status = BookingStatus.DRAFT;
        this.subtotal = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.taxAmount = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
        this.amountPaid = BigDecimal.ZERO;
        this.amountDue = BigDecimal.ZERO;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        LocalDateTime now = LocalDateTime.now();
        if (bookingDate == null) {
            bookingDate = now;
        }
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (status == null) {
            status = BookingStatus.DRAFT;
        }
        if (subtotal == null) {
            subtotal = BigDecimal.ZERO;
        }
        if (discountAmount == null) {
            discountAmount = BigDecimal.ZERO;
        }
        if (taxAmount == null) {
            taxAmount = BigDecimal.ZERO;
        }
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }
        if (amountPaid == null) {
            amountPaid = BigDecimal.ZERO;
        }
        if (amountDue == null) {
            amountDue = BigDecimal.ZERO;
        }
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public UUID getId() {
        return id;
    }
    public String getBookingNumber() {
        return bookingNumber;
    }
    public void setBookingNumber(String bookingNumber) {
        this.bookingNumber = bookingNumber;
    }
    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    public Contract getContract() {
        return contract;
    }
    public void setContract(Contract contract) {
        this.contract = contract;
    }
    public BookingStatus getStatus() {
        return status;
    }
    public void setStatus(BookingStatus status) {
        this.status = status;
    }
    public BookingSource getBookingSource() {
        return bookingSource;
    }
    public void setBookingSource(BookingSource bookingSource) {
        this.bookingSource = bookingSource;
    }
    public LocalDateTime getBookingDate() {
        return bookingDate;
    }
    public CustomerContact getRequestedByContact() {
        return requestedByContact;
    }
    public void setRequestedByContact(CustomerContact requestedByContact) {
        this.requestedByContact = requestedByContact;
    }
    public String getCurrency() {
        return currency;
    }
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    public BigDecimal getTaxAmount() {
        return taxAmount;
    }
    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    public BigDecimal getAmountPaid() {
        return amountPaid;
    }
    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }
    public BigDecimal getAmountDue() {
        return amountDue;
    }
    public void setAmountDue(BigDecimal amountDue) {
        this.amountDue = amountDue;
    }
    public String getSpecialInstructions() {
        return specialInstructions;
    }
    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
    public String getInternalNotes() {
        return internalNotes;
    }
    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}