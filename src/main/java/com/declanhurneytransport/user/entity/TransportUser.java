package com.declanhurneytransport.user.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(
    name = "transportuser",
    indexes = {
        @Index(
            name = "idx_user_status",
            columnList = "status"
        ),
        @Index(
            name = "idx_user_last_login_at",
            columnList = "lastloginat"
        )
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_user_username",
            columnNames = "username"
        ),
        @UniqueConstraint(
            name = "uq_user_email",
            columnNames = "email"
        )
    }
)
public class TransportUser {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 100)
    @Column(name = "username", nullable = false, length = 100)
    private String username;
    @NotBlank
    @Email
    @Size(max = 255)
    @Column(name = "email", nullable = false, length = 255)
    private String email;
    @NotBlank
    @Size(max = 255)
    @Column(name = "passwordhash", nullable = false, length = 255)
    private String passwordHash;
    @NotBlank
    @Size(max = 100)
    @Column(name = "firstname", nullable = false, length = 100)
    private String firstName;
    @NotBlank
    @Size(max = 100)
    @Column(name = "lastname", nullable = false, length = 100)
    private String lastName;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "user_status"
    )
    private UserStatus status = UserStatus.ACTIVE;
    @Column(name = "lastloginat")
    private LocalDateTime lastLoginAt;
    @NotNull
    @Column(
        name = "createdat",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;
    @NotNull
    @Column(
        name = "updatedat",
        nullable = false
    )
    private LocalDateTime updatedAt;
    protected TransportUser() {
        // Required by JPA.
    }
    public TransportUser(
        String username,
        String email,
        String passwordHash,
        String firstName,
        String lastName
    ) {
        setUsername(username);
        setEmail(email);
        setPasswordHash(passwordHash);
        setFirstName(firstName);
        setLastName(lastName);
        this.status = UserStatus.ACTIVE;
    }
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = UserStatus.ACTIVE;
        }
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
    public boolean isInactive() {
        return status == UserStatus.INACTIVE;
    }
    public boolean isSuspended() {
        return status == UserStatus.SUSPENDED;
    }
    public boolean isLocked() {
        return status == UserStatus.LOCKED;
    }
    public void activate() {
        this.status = UserStatus.ACTIVE;
    }
    public void deactivate() {
        this.status = UserStatus.INACTIVE;
    }
    public void suspend() {
        this.status = UserStatus.SUSPENDED;
    }
    public void lock() {
        this.status = UserStatus.LOCKED;
    }
    public void recordSuccessfulLogin() {
        this.lastLoginAt = LocalDateTime.now();
    }
    public UUID getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = requireText(username, "Username", 100);
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = requireText(email, "Email", 255);
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = requireText(passwordHash, "Password hash", 255);
    }
    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = requireText(firstName, "First name", 100);
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = requireText(lastName, "Last name", 100);
    }
    public UserStatus getStatus() {
        return status;
    }
    public void setStatus(UserStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        this.status = status;
    }
    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }
    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    private static String requireText(
        String value,
        String fieldName,
        int maxLength
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                fieldName + " must not be blank"
            );
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(
                fieldName + " must not exceed " + maxLength + " characters"
            );
        }
        return value;
    }
}