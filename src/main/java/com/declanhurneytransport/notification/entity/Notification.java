package com.declanhurneytransport.notification.entity;
import com.declanhurneytransport.booking.entity.Booking;
import com.declanhurneytransport.customer.entity.Customer;
import jakarta.persistence.CheckConstraint;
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
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
@Entity
@Table(
    name = "\"notification\"",
    indexes = {
        @Index(
            name = "idx_notification_customer_id",
            columnList = "\"customerId\""
        ),
        @Index(
            name = "idx_notification_booking_id",
            columnList = "\"bookingId\""
        ),
        @Index(
            name = "idx_notification_type",
            columnList = "\"notificationType\""
        ),
        @Index(
            name = "idx_notification_channel",
            columnList = "channel"
        ),
        @Index(
            name = "idx_notification_status",
            columnList = "status"
        ),
        @Index(
            name = "idx_notification_scheduled_at",
            columnList = "\"scheduledAt\""
        ),
        @Index(
            name = "idx_notification_sent_at",
            columnList = "\"sentAt\""
        )
    },
    check = {
        @CheckConstraint(
            name = "chk_notification_sent_at",
            constraint = "\"sentAt\" IS NULL OR \"scheduledAt\" IS NULL OR \"sentAt\" >= \"scheduledAt\""
        )
    }
)
public class Notification {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "\"customerId\"",
        foreignKey = @ForeignKey(name = "fk_notification_customer")
    )
    private Customer customer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "\"bookingId\"",
        foreignKey = @ForeignKey(name = "fk_notification_booking")
    )
    private Booking booking;
    @NotBlank
    @Size(max = 255)
    @Column(name = "recipient", nullable = false, length = 255)
    private String recipient;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "\"notificationType\"",
        nullable = false,
        columnDefinition = "notification_type"
    )
    private NotificationType notificationType;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "channel",
        nullable = false,
        columnDefinition = "notification_channel"
    )
    private NotificationChannel channel;
    @Size(max = 255)
    @Column(name = "subject", length = 255)
    private String subject;
    @NotBlank
    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;
    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(
        name = "status",
        nullable = false,
        columnDefinition = "notification_status"
    )
    private NotificationStatus status = NotificationStatus.PENDING;
    @Column(name = "\"scheduledAt\"")
    private LocalDateTime scheduledAt;
    @Column(name = "\"sentAt\"")
    private LocalDateTime sentAt;
    @Column(name = "\"failureReason\"", columnDefinition = "TEXT")
    private String failureReason;
    protected Notification() {
        // Required by JPA.
    }
    public Notification(
        String recipient,
        NotificationType notificationType,
        NotificationChannel channel,
        String message
    ) {
        setRecipient(recipient);
        this.notificationType = Objects.requireNonNull(
            notificationType,
            "Notification type must not be null"
        );
        this.channel = Objects.requireNonNull(
            channel,
            "Notification channel must not be null"
        );
        setMessage(message);
        this.status = NotificationStatus.PENDING;
    }
    public Notification(
        Customer customer,
        Booking booking,
        String recipient,
        NotificationType notificationType,
        NotificationChannel channel,
        String subject,
        String message
    ) {
        this(
            recipient,
            notificationType,
            channel,
            message
        );
        this.customer = customer;
        this.booking = booking;
        this.subject = subject;
    }
    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (status == null) {
            status = NotificationStatus.PENDING;
        }
    }
    /**
     * Checks the database constraint:
     * sentAt must not precede scheduledAt when both are supplied.
     */
    public boolean hasValidDeliveryDates() {
        return sentAt == null
            || scheduledAt == null
            || !sentAt.isBefore(scheduledAt);
    }
    public boolean isPending() {
        return status == NotificationStatus.PENDING;
    }
    public boolean isScheduled() {
        return status == NotificationStatus.SCHEDULED;
    }
    public boolean isSent() {
        return status == NotificationStatus.SENT;
    }
    public boolean isFailed() {
        return status == NotificationStatus.FAILED;
    }
    public boolean isCancelled() {
        return status == NotificationStatus.CANCELLED;
    }
    public boolean isTerminal() {
        return status == NotificationStatus.SENT
            || status == NotificationStatus.FAILED
            || status == NotificationStatus.CANCELLED;
    }
    public boolean isReadyToSend(LocalDateTime now) {
        Objects.requireNonNull(now, "Current date and time must not be null");
        return (status == NotificationStatus.PENDING
                || status == NotificationStatus.SCHEDULED)
            && (scheduledAt == null || !scheduledAt.isAfter(now));
    }
    public void schedule(LocalDateTime scheduledAt) {
        Objects.requireNonNull(
            scheduledAt,
            "Scheduled date and time must not be null"
        );
        if (isTerminal()) {
            throw new IllegalStateException(
                "A terminal notification cannot be scheduled"
            );
        }
        if (sentAt != null && sentAt.isBefore(scheduledAt)) {
            throw new IllegalArgumentException(
                "Scheduled time cannot be after the recorded sent time"
            );
        }
        this.scheduledAt = scheduledAt;
        this.status = NotificationStatus.SCHEDULED;
    }
    public void markSent(LocalDateTime sentAt) {
        Objects.requireNonNull(
            sentAt,
            "Sent date and time must not be null"
        );
        if (status == NotificationStatus.CANCELLED) {
            throw new IllegalStateException(
                "A cancelled notification cannot be marked as sent"
            );
        }
        if (scheduledAt != null && sentAt.isBefore(scheduledAt)) {
            throw new IllegalArgumentException(
                "Sent time cannot precede the scheduled time"
            );
        }
        this.sentAt = sentAt;
        this.status = NotificationStatus.SENT;
        this.failureReason = null;
    }
    public void markFailed(String failureReason) {
        if (status == NotificationStatus.SENT
            || status == NotificationStatus.CANCELLED) {
            throw new IllegalStateException(
                "A sent or cancelled notification cannot be marked as failed"
            );
        }
        this.failureReason = failureReason;
        this.status = NotificationStatus.FAILED;
    }
    public void cancel() {
        if (status == NotificationStatus.SENT
            || status == NotificationStatus.FAILED) {
            throw new IllegalStateException(
                "A sent or failed notification cannot be cancelled"
            );
        }
        this.status = NotificationStatus.CANCELLED;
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
    public Booking getBooking() {
        return booking;
    }
    public void setBooking(Booking booking) {
        this.booking = booking;
    }
    public String getRecipient() {
        return recipient;
    }
    public void setRecipient(String recipient) {
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException(
                "Recipient must not be blank"
            );
        }
        if (recipient.length() > 255) {
            throw new IllegalArgumentException(
                "Recipient must not exceed 255 characters"
            );
        }
        this.recipient = recipient;
    }
    public NotificationType getNotificationType() {
        return notificationType;
    }
    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = Objects.requireNonNull(
            notificationType,
            "Notification type must not be null"
        );
    }
    public NotificationChannel getChannel() {
        return channel;
    }
    public void setChannel(NotificationChannel channel) {
        this.channel = Objects.requireNonNull(
            channel,
            "Notification channel must not be null"
        );
    }
    public String getSubject() {
        return subject;
    }
    public void setSubject(String subject) {
        if (subject != null && subject.length() > 255) {
            throw new IllegalArgumentException(
                "Subject must not exceed 255 characters"
            );
        }
        this.subject = subject;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                "Message must not be blank"
            );
        }
        this.message = message;
    }
    public NotificationStatus getStatus() {
        return status;
    }
    public void setStatus(NotificationStatus status) {
        this.status = Objects.requireNonNull(
            status,
            "Notification status must not be null"
        );
    }
    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }
    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
    public LocalDateTime getSentAt() {
        return sentAt;
    }
    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
    public String getFailureReason() {
        return failureReason;
    }
    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
}