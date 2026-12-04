package com.declanhurneytransport.userrole.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
@Embeddable
public class UserRoleId implements Serializable {
    private static final long serialVersionUID = 1L;
    @Column(name = "userid", nullable = false)
    private UUID userId;
    @Column(name = "roleId", nullable = false)
    private UUID roleId;
    protected UserRoleId() {
        // Required by JPA.
    }
    public UserRoleId(UUID userId, UUID roleId) {
        this.userId = Objects.requireNonNull(
            userId,
            "User ID must not be null"
        );
        this.roleId = Objects.requireNonNull(
            roleId,
            "Role ID must not be null"
        );
    }
    public UUID getUserId() {
        return userId;
    }
    public UUID getRoleId() {
        return roleId;
    }
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof UserRoleId other)) {
            return false;
        }
        return Objects.equals(userId, other.userId)
            && Objects.equals(roleId, other.roleId);
    }
    @Override
    public int hashCode() {
        return Objects.hash(userId, roleId);
    }
}