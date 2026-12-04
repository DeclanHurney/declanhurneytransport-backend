package com.declanhurneytransport.auditlog.entity;
import com.fasterxml.jackson.databind.JsonNode;
import com.declanhurneytransport.user.entity.TransportUser;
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
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
@Entity
@Table(
    name = "\"auditlog\"",
    indexes = {
        @Index(
            name = "idx_audit_log_entity",
            columnList = "\"entityType\", \"entityId\""
        ),
        @Index(
            name = "idx_audit_log_user_id",
            columnList = "\"userId\""
        ),
        @Index(
            name = "idx_audit_log_action",
            columnList = "action"
        ),
        @Index(
            name = "idx_audit_log_timestamp",
            columnList = "\"timestamp\""
        ),
        @Index(
            name = "idx_audit_log_ip_address",
            columnList = "\"ipAddress\""
        )
    }
)
public class AuditLog {
    @Id
    @Column(
        name = "id",
        nullable = false,
        updatable = false
    )
    private UUID id;
    @NotBlank
    @Size(max = 100)
    @Column(
        name = "\"entityType\"",
        nullable = false,
        length = 100,
        updatable = false
    )
    private String entityType;
    @Column(
        name = "\"entityId\"",
        updatable = false
    )
    private UUID entityId;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "action",
        nullable = false,
        columnDefinition = "audit_action",
        updatable = false
    )
    private AuditAction action;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "\"userId\"",
        foreignKey = @ForeignKey(name = "fk_audit_log_user"),
        updatable = false
    )
    private TransportUser user;
    @NotNull
    @Column(
        name = "\"timestamp\"",
        nullable = false,
        updatable = false
    )
    private LocalDateTime timestamp;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        name = "\"oldValue\"",
        columnDefinition = "jsonb",
        updatable = false
    )
    private JsonNode oldValue;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        name = "\"newValue\"",
        columnDefinition = "jsonb",
        updatable = false
    )
    private JsonNode newValue;
    @JdbcTypeCode(SqlTypes.INET)
    @Column(
        name = "\"ipAddress\"",
        columnDefinition = "inet",
        updatable = false
    )
    private InetAddress ipAddress;
    protected AuditLog() {
        // Required by JPA.
    }
    public AuditLog(
        String entityType,
        UUID entityId,
        AuditAction action,
        TransportUser user,
        JsonNode oldValue,
        JsonNode newValue,
        InetAddress ipAddress
    ) {
        this.entityType = Objects.requireNonNull(
            entityType,
            "Entity type must not be null"
        );
        this.entityId = entityId;
        this.action = Objects.requireNonNull(
            action,
            "Audit action must not be null"
        );
        this.user = user;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.ipAddress = ipAddress;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
    public boolean hasUser() {
        return user != null;
    }
    public boolean hasEntityId() {
        return entityId != null;
    }
    public boolean hasOldValue() {
        return oldValue != null;
    }
    public boolean hasNewValue() {
        return newValue != null;
    }
    public boolean hasIpAddress() {
        return ipAddress != null;
    }
    public boolean isCreateAction() {
        return action == AuditAction.CREATE;
    }
    public boolean isUpdateAction() {
        return action == AuditAction.UPDATE;
    }
    public boolean isDeleteAction() {
        return action == AuditAction.DELETE;
    }
    public boolean isAuthenticationAction() {
        return action == AuditAction.LOGIN
            || action == AuditAction.LOGOUT;
    }
    public UUID getId() {
        return id;
    }
    public String getEntityType() {
        return entityType;
    }
    public UUID getEntityId() {
        return entityId;
    }
    public AuditAction getAction() {
        return action;
    }
    public TransportUser getUser() {
        return user;
    }
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public JsonNode getOldValue() {
        return oldValue;
    }
    public JsonNode getNewValue() {
        return newValue;
    }
    public InetAddress getIpAddress() {
        return ipAddress;
    }
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof AuditLog other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
