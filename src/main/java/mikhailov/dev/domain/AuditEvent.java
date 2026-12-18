package mikhailov.dev.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import mikhailov.dev.domain.enums.AuditEventType;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Getter
@Table(name = "audit_events")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 100)
    private AuditEventType eventType;

    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "account_number", length = 34)
    private String accountNumber;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private boolean success;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public AuditEvent(AuditEventType eventType, String entityType,
                      Long entityId, String accountNumber,
                      String message, boolean success) {
        this.eventType = eventType;
        this.entityType = entityType;
        this.entityId = entityId;
        this.accountNumber = accountNumber;
        this.message = message;
        this.success = success;
    }
}