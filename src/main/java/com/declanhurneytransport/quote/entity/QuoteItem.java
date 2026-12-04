package com.declanhurneytransport.quote.entity;
import com.declanhurneytransport.service.entity.Service;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;
@Entity
@Table(name = "\"quoteitem\"")
public class QuoteItem {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"quoteId\"", nullable = false)
    private Quote quote;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "\"serviceId\"", nullable = false)
    private Service service;
    @NotBlank
    @Size(max = 255)
    @Column(name = "description", nullable = false, length = 255)
    private String description;
    @NotNull
    @Positive
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;
    @NotNull
    @DecimalMin("0.00")
    @Column(
        name = "\"unitPrice\"",
        nullable = false,
        precision = 18,
        scale = 2
    )
    private BigDecimal unitPrice = BigDecimal.ZERO;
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
    protected QuoteItem() {
        // Required by JPA
    }
    public QuoteItem(
            Quote quote,
            Service service,
            String description
    ) {
        this.quote = quote;
        this.service = service;
        this.description = description;
        this.quantity = 1;
        this.unitPrice = BigDecimal.ZERO;
        this.discountAmount = BigDecimal.ZERO;
        this.taxAmount = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (quantity == null) {
            quantity = 1;
        }
        if (unitPrice == null) {
            unitPrice = BigDecimal.ZERO;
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
    }
    public UUID getId() {
        return id;
    }
    public Quote getQuote() {
        return quote;
    }
    public void setQuote(Quote quote) {
        this.quote = quote;
    }
    public Service getService() {
        return service;
    }
    public void setService(Service service) {
        this.service = service;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public Integer getQuantity() {
        return quantity;
    }
    public void setQuantity(Integer quantity) {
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
}