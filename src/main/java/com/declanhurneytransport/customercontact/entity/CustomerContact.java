package com.declanhurneytransport.customercontact.entity;
import com.declanhurneytransport.customer.entity.Customer;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
@Entity
@Table(
    name = "\"customercontact\"",
    indexes = {
        @Index(
            name = "idx_customer_contact_customer_id",
            columnList = "\"customerId\""
        ),
        @Index(
            name = "idx_customer_contact_contact_type",
            columnList = "\"contactType\""
        ),
        @Index(
            name = "idx_customer_contact_is_primary",
            columnList = "\"isPrimary\""
        ),
        @Index(
            name = "idx_customer_contact_is_active",
            columnList = "\"isActive\""
        )
    }
)
public class CustomerContact {
    @Id
    @Column(
        name = "id",
        nullable = false,
        updatable = false
    )
    private UUID id;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "\"customerId\"",
        nullable = false,
        foreignKey = @ForeignKey(
            name = "fk_customer_contact_customer"
        )
    )
    private Customer customer;
    @NotBlank
    @Size(max = 100)
    @Column(
        name = "\"firstName\"",
        nullable = false,
        length = 100
    )
    private String firstName;
    @NotBlank
    @Size(max = 100)
    @Column(
        name = "\"lastName\"",
        nullable = false,
        length = 100
    )
    private String lastName;
    @Size(max = 150)
    @Column(
        name = "\"jobTitle\"",
        length = 150
    )
    private String jobTitle;
    @Email
    @Size(max = 255)
    @Column(length = 255)
    private String email;
    @Size(max = 50)
    @Column(length = 50)
    private String phone;
    @Size(max = 50)
    @Column(length = 50)
    private String mobile;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"contactType\"",
        nullable = false,
        columnDefinition = "customer_contact_type"
    )
    private CustomerContactType contactType =
        CustomerContactType.GENERAL;
    @NotNull
    @Column(
        name = "\"isPrimary\"",
        nullable = false
    )
    private Boolean primaryContact = false;
    @NotNull
    @Column(
        name = "\"isActive\"",
        nullable = false
    )
    private Boolean active = true;
    @NotNull
    @Column(
        name = "\"createdAt\"",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;
    @NotNull
    @Column(
        name = "\"updatedAt\"",
        nullable = false
    )
    private LocalDateTime updatedAt;
    protected CustomerContact() {
        // Required by JPA.
    }
    public CustomerContact(
        Customer customer,
        String firstName,
        String lastName
    ) {
        this.customer = Objects.requireNonNull(
            customer,
            "Customer must not be null"
        );
        this.firstName = Objects.requireNonNull(
            firstName,
            "First name must not be null"
        );
        this.lastName = Objects.requireNonNull(
            lastName,
            "Last name must not be null"
        );
        this.contactType = CustomerContactType.GENERAL;
        this.primaryContact = false;
        this.active = true;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (contactType == null) {
            contactType = CustomerContactType.GENERAL;
        }
        if (primaryContact == null) {
            primaryContact = false;
        }
        if (active == null) {
            active = true;
        }
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public String getFullName() {
        return (firstName == null ? "" : firstName)
            + " "
            + (lastName == null ? "" : lastName);
    }
    public boolean hasEmail() {
        return email != null && !email.isBlank();
    }
    public boolean hasPhone() {
        return phone != null && !phone.isBlank();
    }
    public boolean hasMobile() {
        return mobile != null && !mobile.isBlank();
    }
    public boolean hasContactNumber() {
        return hasPhone() || hasMobile();
    }
    public boolean canBeContacted() {
        return Boolean.TRUE.equals(active)
            && (hasEmail() || hasContactNumber());
    }
    public boolean isBillingContact() {
        return contactType == CustomerContactType.BILLING
            || contactType == CustomerContactType.FINANCE;
    }
    public void activate() {
        active = true;
    }
    public void deactivate() {
        active = false;
        primaryContact = false;
    }
    public void markAsPrimary() {
        if (!Boolean.TRUE.equals(active)) {
            throw new IllegalStateException(
                "An inactive contact cannot be marked as primary"
            );
        }
        primaryContact = true;
    }
    public void removePrimaryStatus() {
        primaryContact = false;
    }
    public UUID getId() {
        return id;
    }
    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = Objects.requireNonNull(
            customer,
            "Customer must not be null"
        );
    }
    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    public String getJobTitle() {
        return jobTitle;
    }
    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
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
    public String getMobile() {
        return mobile;
    }
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
    public CustomerContactType getContactType() {
        return contactType;
    }
    public void setContactType(CustomerContactType contactType) {
        this.contactType = Objects.requireNonNull(
            contactType,
            "Contact type must not be null"
        );
    }
    public Boolean getPrimaryContact() {
        return primaryContact;
    }
    public void setPrimaryContact(Boolean primaryContact) {
        this.primaryContact = primaryContact;
    }
    public Boolean getActive() {
        return active;
    }
    public void setActive(Boolean active) {
        this.active = active;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof CustomerContact other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}