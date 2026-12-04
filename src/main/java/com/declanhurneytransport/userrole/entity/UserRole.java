package com.declanhurneytransport.userrole.entity;
import com.declanhurneytransport.role.entity.Role;
import com.declanhurneytransport.user.entity.TransportUser;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.util.Objects;
@Entity
@Table(
    name = "userrole",
    indexes = {
        @Index(
            name = "idx_user_role_role_id",
            columnList = "roleid"
        )
    }
)
public class UserRole {
    @EmbeddedId
    private UserRoleId id;
    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "userid",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_user_role_user")
    )
    private TransportUser user;
    @MapsId("roleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "roleid",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_user_role_role")
    )
    private Role role;
    protected UserRole() {
        // Required by JPA.
    }
    public UserRole(TransportUser user, Role role) {
        this.user = Objects.requireNonNull(
            user,
            "User must not be null"
        );
        this.role = Objects.requireNonNull(
            role,
            "Role must not be null"
        );
        if (user.getId() == null) {
            throw new IllegalArgumentException(
                "User must have an ID before assigning a role"
            );
        }
        if (role.getId() == null) {
            throw new IllegalArgumentException(
                "Role must have an ID before assigning it to a user"
            );
        }
        this.id = new UserRoleId(user.getId(), role.getId());
    }
    public UserRoleId getId() {
        return id;
    }
    public TransportUser getUser() {
        return user;
    }
    public Role getRole() {
        return role;
    }
}
