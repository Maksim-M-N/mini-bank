package mikhailov.dev.web.mapper;

import mikhailov.dev.domain.AuditEvent;
import mikhailov.dev.web.dto.response.AuditEventResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuditWebMapper {
    public AuditEventResponse toResponse(AuditEvent auditEvent) {
        return new AuditEventResponse(
                auditEvent.getId(),
                auditEvent.getEventType(),
                auditEvent.getEntityType(),
                auditEvent.getEntityId(),
                auditEvent.getAccountNumber(),
                auditEvent.getMessage(),
                auditEvent.isSuccess(),
                auditEvent.getCreatedAt()
        );
    }

    public List<AuditEventResponse> toResponseList(List<AuditEvent> events) {
        return events.stream()
                .map(this::toResponse)
                .toList();
    }

    public Page<AuditEventResponse> toResponsePage(Page<AuditEvent> events) {
        return events.map(this::toResponse);
    }
}