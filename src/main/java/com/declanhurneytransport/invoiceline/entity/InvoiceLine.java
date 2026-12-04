package com.declanhurneytransport.invoiceline.entity;
import java.math.BigDecimal;
import java.util.UUID;

import com.declanhurneytransport.booking.entity.BookingItem;
import com.declanhurneytransport.invoice.entity.Invoice;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
@Entity
@Table(
    name = "\"invoiceline\"", check = {
        @CheckConstraint(
            name = "chk_invoiceline_quantity",
            constraint = "quantity > 0"
        ),
        @CheckConstraint(
            name = "chk_invoiceline_unitprice",
            constraint = "\"unitPrice\" >= 0"
        ),
        @CheckConstraint(
            name = "chk_invoiceline_discountamount",
            constraint = "\"discountAmount\" >= 0"
        ),
        @CheckConstraint(
            name = "chk_invoiceline_taxrate",
            constraint = "\"taxRate\" >= 0 AND \"taxRate\" <= 100"
        ),
        @CheckConstraint(
            name = "chk_invoiceline_taxamount",
            constraint = "\"taxAmount\" >= 0"
        ),
        @CheckConstraint(
            name = "chk_invoiceline_linetotal",
            constraint = "\"lineTotal\" >= 0"
        )
    }
)
public class InvoiceLine {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"invoiceId\"",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_invoiceline_invoice")
    )
    private Invoice invoice;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "\"bookingItemId\"",
        foreignKey = @ForeignKey(name = "fk_invoiceline_bookingitem")
    )
    private BookingItem bookingItem;
    @NotBlank
    @Size(max = 500)
    @Column(name = "description", nullable = false, length = 500)
    private String description;
    @NotNull
    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    @Column(
        name = "quantity",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal quantity = BigDecimal.ONE;
    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 16, fraction = 2)
    @Column(
        name = "\"unitPrice\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal unitPrice = BigDecimal.ZERO;
    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 16, fraction = 2)
    @Column(
        name = "\"discountAmount\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal discountAmount = BigDecimal.ZERO;
    @NotNull
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100.00")
    @Digits(integer = 3, fraction = 2)
    @Column(
        name = "\"taxRate\"",
        nullable = false,
        precision = 5,
        scale = 2
    )
    private BigDecimal taxRate = BigDecimal.ZERO;
    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 16, fraction = 2)
    @Column(
        name = "\"taxAmount\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal taxAmount = BigDecimal.ZERO;
    @NotNull
    @DecimalMin(value = "0.00")
    @Digits(integer = 16, fraction = 2)
    @Column(
        name = "\"lineTotal\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal lineTotal = BigDecimal.ZERO;
    protected InvoiceLine() {
        // Required by JPA
    }
    public InvoiceLine(
        Invoice invoice,
        String description,
        BigDecimal quantity,
        BigDecimal unitPrice
    ) {
        this.invoice = invoice;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (quantity == null) {
            quantity = BigDecimal.ONE;
        }
        if (unitPrice == null) {
            unitPrice = BigDecimal.ZERO;
        }
        if (discountAmount == null) {
            discountAmount = BigDecimal.ZERO;
        }
        if (taxRate == null) {
            taxRate = BigDecimal.ZERO;
        }
        if (taxAmount == null) {
            taxAmount = BigDecimal.ZERO;
        }
        if (lineTotal == null) {
            lineTotal = BigDecimal.ZERO;
        }
    }
    /**
     * Calculates the line total using the current values:
     * (quantity * unit price) - discount + tax.
     *
     * This method updates the lineTotal field.
     */
    public void calculateLineTotal() {
        BigDecimal grossAmount = quantity.multiply(unitPrice);
        BigDecimal netAmount = grossAmount.subtract(discountAmount);
        if (netAmount.signum() < 0) {
            throw new IllegalArgumentException(
                "Discount amount cannot exceed the gross line amount."
            );
        }
        lineTotal = netAmount.add(taxAmount);
    }
    /**
     * Calculates tax based on the amount after discount.
     * Rounds to two decimal places using HALF_UP.
     */
    public void calculateTaxAmount() {
        BigDecimal taxableAmount =
            quantity.multiply(unitPrice).subtract(discountAmount);
        if (taxableAmount.signum() < 0) {
            throw new IllegalArgumentException(
                "Discount amount cannot exceed the gross line amount."
            );
        }
        taxAmount = taxableAmount
            .multiply(taxRate)
            .divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
    }
    public UUID getId() {
        return id;
    }
    public Invoice getInvoice() {
        return invoice;
    }
    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }
    public BookingItem getBookingItem() {
        return bookingItem;
    }
    public void setBookingItem(BookingItem bookingItem) {
        this.bookingItem = bookingItem;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public BigDecimal getQuantity() {
        return quantity;
    }
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    public BigDecimal getTaxRate() {
        return taxRate;
    }
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
    public BigDecimal getTaxAmount() {
        return taxAmount;
    }
    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }
    public BigDecimal getLineTotal() {
        return lineTotal;
    }
    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }
}