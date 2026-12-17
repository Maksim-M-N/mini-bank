package mikhailov.dev.web.dto.response;

import mikhailov.dev.domain.enums.AuditEventType;

import java.time.Instant;

public record AuditEventResponse(
        Long id,
        AuditEventType eventType,
        String entityType,
        Long entityId,
        String accountNumber,
        String message,
        boolean success,
        Instant createdAt
) {}
