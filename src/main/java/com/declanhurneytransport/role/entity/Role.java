package com.declanhurneytransport.role.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
@Entity
@Table(
    name = "role",
    indexes = {
        @Index(
            name = "idx_role_name",
            columnList = "name"
        )
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_role_code",
            columnNames = "code"
        )
    }
)
public class Role {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @NotBlank
    @Size(max = 50)
    @Column(name = "code", nullable = false, length = 50)
    private String code;
    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    protected Role() {
        // Required by JPA.
    }
    public Role(String code, String name) {
        setCode(code);
        setName(name);
    }
    public Role(String code, String name, String description) {
        this(code, name);
        this.description = description;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
    public UUID getId() {
        return id;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = requireText(code, "Role code", 50);
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = requireText(name, "Role name", 255);
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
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