package com.declanhurneytransport.customer.entity;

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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "\"customer\"",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_customer_number",
            columnNames = {"customernumber"}
        )
    }
)
public class Customer {

    // --------------------------------------------------
    // Primary key
    // --------------------------------------------------

    @Id
    @Column(
        name = "id",
        nullable = false,
        updatable = false
    )
    private UUID Id;


    // --------------------------------------------------
    // Customer identification
    // --------------------------------------------------

    @NotBlank
    @Size(max = 50)
    @Column(
        name = "customernumber",
        nullable = false,
        length = 50
    )
    private String customerNumber;


    // --------------------------------------------------
    // Customer classification
    // --------------------------------------------------

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "customertype",
        nullable = false,
        columnDefinition = "customer_type"
    )
    private CustomerType customerType;


    // --------------------------------------------------
    // Customer details
    // --------------------------------------------------

    @NotBlank
    @Size(max = 255)
    @Column(
        name = "name",
        nullable = false,
        length = 255
    )
    private String name;


    @Size(max = 255)
    @Column(
        name = "legalname",
        length = 255
    )
    private String legalName;


    @Size(max = 100)
    @Column(
        name = "registrationnumber",
        length = 100
    )
    private String registrationNumber;


    @Size(max = 100)
    @Column(
        name = "taxnumber",
        length = 100
    )
    private String taxNumber;


    // --------------------------------------------------
    // Contact details
    // --------------------------------------------------

    @Email
    @Size(max = 255)
    @Column(
        name = "email",
        length = 255
    )
    private String email;


    @Size(max = 50)
    @Column(
        name = "phone",
        length = 50
    )
    private String phone;


    // --------------------------------------------------
    // Customer status
    // --------------------------------------------------

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "customer_status"
    )
    private CustomerStatus status = CustomerStatus.ACTIVE;


    // --------------------------------------------------
    // Billing address
    // --------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "billingaddressid",
        foreignKey = @ForeignKey(
            name = "fk_customer_billing_address"
        )
    )
    private Address billingAddress;


    // --------------------------------------------------
    // Billing configuration
    // --------------------------------------------------

    @Size(min = 3, max = 3)
    @Column(
        name = "defaultcurrency",
        columnDefinition = "CHAR(3)",
        length = 3
    )
    private String defaultCurrency;


    @PositiveOrZero
    @Column(name = "paymentterms")
    private Integer paymentTerms;


    @PositiveOrZero
    @Column(
        name = "creditlimit",
        precision = 18,
        scale = 2
    )
    private BigDecimal creditLimit;


    // --------------------------------------------------
    // Notes
    // --------------------------------------------------

    @Column(
        name = "notes",
        columnDefinition = "TEXT"
    )
    private String notes;


    // --------------------------------------------------
    // Audit timestamps
    // --------------------------------------------------

    @Column(
        name = "createdat",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;


    @Column(
        name = "updatedat",
        nullable = false
    )
    private LocalDateTime updatedAt;


    // --------------------------------------------------
    // Constructors
    // --------------------------------------------------

    protected Customer() {
        // Required by JPA
    }


    public Customer(
        String customerNumber,
        CustomerType customerType,
        String name
    ) {
        this.customerNumber = customerNumber;
        this.customerType = customerType;
        this.name = name;
        this.status = CustomerStatus.ACTIVE;
    }


    // --------------------------------------------------
    // Entity lifecycle callbacks
    // --------------------------------------------------

    @PrePersist
	public void onCreate() {

        if (Id == null) {
            Id = UUID.randomUUID();
        }

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }

        if (status == null) {
            status = CustomerStatus.ACTIVE;
        }
    }


    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }


    // --------------------------------------------------
    // Getters and setters
    // --------------------------------------------------

    public UUID getId() {
        return Id;
    }


    public String getCustomerNumber() {
        return customerNumber;
    }

    public void setCustomerNumber(String customerNumber) {
        this.customerNumber = customerNumber;
    }


    public CustomerType getCustomerType() {
        return customerType;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getLegalName() {
        return legalName;
    }

    public void setLegalName(String legalName) {
        this.legalName = legalName;
    }


    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }


    public String getTaxNumber() {
        return taxNumber;
    }

    public void setTaxNumber(String taxNumber) {
        this.taxNumber = taxNumber;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }


    public CustomerStatus getStatus() {
        return status;
    }

    public void setStatus(CustomerStatus status) {
        this.status = status;
    }


    public Address getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(Address billingAddress) {
        this.billingAddress = billingAddress;
    }


    public String getDefaultCurrency() {
        return defaultCurrency;
    }

    public void setDefaultCurrency(String defaultCurrency) {
        this.defaultCurrency = defaultCurrency;
    }


    public Integer getPaymentTerms() {
        return paymentTerms;
    }

    public void setPaymentTerms(Integer paymentTerms) {
        this.paymentTerms = paymentTerms;
    }


    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }


    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

}