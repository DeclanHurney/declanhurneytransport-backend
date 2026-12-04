package com.declanhurneytransport.invoice.entity;
import com.declanhurneytransport.address.entity.Address;
import com.declanhurneytransport.booking.entity.Booking;
import com.declanhurneytransport.contract.entity.Contract;
import com.declanhurneytransport.customer.entity.Customer;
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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(name = "\"invoice\"")
public class Invoice {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(
        name = "\"invoiceNumber\"",
        nullable = false,
        length = 50,
        unique = true
    )
    private String invoiceNumber;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"customerId\"", nullable = false)
    private Customer customer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"bookingId\"")
    private Booking booking;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"contractId\"")
    private Contract contract;
    @NotNull
    @Column(name = "\"invoiceDate\"", nullable = false)
    private LocalDate invoiceDate;
    @NotNull
    @Column(name = "\"dueDate\"", nullable = false)
    private LocalDate dueDate;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "invoice_status"
    )
    private InvoiceStatus status = InvoiceStatus.DRAFT;
    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(name = "currency", nullable = false, length = 3)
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
    @Column(
        name = "\"taxAmount\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal taxAmount = BigDecimal.ZERO;
    @NotNull
    @DecimalMin("0.00")
    @Column(
        name = "\"totalAmount\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal totalAmount = BigDecimal.ZERO;
    @NotNull
    @DecimalMin("0.00")
    @Column(
        name = "\"amountPaid\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal amountPaid = BigDecimal.ZERO;
    @NotNull
    @DecimalMin("0.00")
    @Column(
        name = "\"amountDue\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal amountDue = BigDecimal.ZERO;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "\"billingAddressId\"")
    private Address billingAddress;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    protected Invoice() {
        // Required by JPA
    }
    public Invoice(
            String invoiceNumber,
            Customer customer,
            LocalDate invoiceDate,
            LocalDate dueDate,
            String currency
    ) {
        this.invoiceNumber = invoiceNumber;
        this.customer = customer;
        this.invoiceDate = invoiceDate;
        this.dueDate = dueDate;
        this.currency = currency;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = InvoiceStatus.DRAFT;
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
    /**
     * Checks whether the due date is on or after the invoice date.
     */
    public boolean hasValidDates() {
        return invoiceDate != null
                && dueDate != null
                && !dueDate.isBefore(invoiceDate);
    }
    /**
     * Calculates the remaining balance from the invoice total
     * and the amount already paid.
     *
     * This method does not modify the entity.
     */
    public BigDecimal calculateAmountDue() {
        BigDecimal total = totalAmount != null
                ? totalAmount
                : BigDecimal.ZERO;
        BigDecimal paid = amountPaid != null
                ? amountPaid
                : BigDecimal.ZERO;
        return total.subtract(paid).max(BigDecimal.ZERO);
    }
    /**
     * Updates the outstanding balance.
     *
     * Call from the service layer after changing the total
     * or recording a payment.
     */
    public void updateAmountDue() {
        this.amountDue = calculateAmountDue();
    }
    /**
     * Checks whether the invoice has no remaining balance.
     */
    public boolean isFullyPaid() {
        return calculateAmountDue().compareTo(BigDecimal.ZERO) == 0;
    }
    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public String getInvoiceNumber() {
        return invoiceNumber;
    }
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }
    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    public Booking getBooking() {
        return booking;
    }
    public void setBooking(Booking booking) {
        this.booking = booking;
    }
    public Contract getContract() {
        return contract;
    }
    public void setContract(Contract contract) {
        this.contract = contract;
    }
    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }
    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }
    public LocalDate getDueDate() {
        return dueDate;
    }
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    public InvoiceStatus getStatus() {
        return status;
    }
    public void setStatus(InvoiceStatus status) {
        this.status = status;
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
    public Address getBillingAddress() {
        return billingAddress;
    }
    public void setBillingAddress(Address billingAddress) {
        this.billingAddress = billingAddress;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}