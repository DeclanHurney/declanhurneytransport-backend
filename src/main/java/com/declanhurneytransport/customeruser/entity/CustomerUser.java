package com.declanhurneytransport.customeruser.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import com.declanhurneytransport.customer.entity.Customer;
import com.declanhurneytransport.user.entity.TransportUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "customeruser",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_customer_user_account",
            columnNames = {"userid"}
        )
    }
)
public class CustomerUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "customerid",
        nullable = false,
        foreignKey = @ForeignKey(
            name = "fk_customer_user_customer"
        )
    )
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "userid",
        nullable = false,
        foreignKey = @ForeignKey(
            name = "fk_customer_user_user"
        )
    )
    private TransportUser user;

    @Column(
        name = "createdat",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    protected CustomerUser() {
        // Required by JPA
    }

    public CustomerUser(Customer customer, TransportUser user) {
        this.customer = customer;
        this.user = user;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public TransportUser getUser() {
        return user;
    }

    public void setUser(TransportUser user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}