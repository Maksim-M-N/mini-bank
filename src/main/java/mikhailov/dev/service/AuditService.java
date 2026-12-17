package mikhailov.dev.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.config.BankProperties;
import mikhailov.dev.domain.AuditEvent;
import mikhailov.dev.domain.enums.AuditEventType;
import mikhailov.dev.repository.AuditEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditService {
    private final AuditEventRepository auditEventRepository;
    private final BankProperties properties;

    public List<AuditEvent> findByAccountNumber(String accountNumber) {
        return auditEventRepository.findByAccountNumberOrderByCreatedAtDesc(accountNumber);
    }

    public List<AuditEvent> findByEventType(AuditEventType eventType) {
        return auditEventRepository.findByEventTypeOrderByCreatedAtDesc(eventType);
    }

    public List<AuditEvent> findFailedEvents() {
        return auditEventRepository.findBySuccessFalseOrderByCreatedAtDesc();
    }

    public Page<AuditEvent> findAll(Pageable pageable) {
        return auditEventRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveSuccessEvent(AuditEventType eventType, String entityType,
                                 Long entityId, String accountNumber, String message) {
        saveEvent(eventType, entityType, entityId, accountNumber, message, true);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveFailedEvent(AuditEventType eventType, String entityType,
                                Long entityId, String accountNumber, String message) {
        saveEvent(eventType, entityType, entityId, accountNumber, message, false);
    }

    private void saveEvent(AuditEventType eventType, String entityType,
                           Long entityId, String accountNumber,
                           String message, boolean success) {

        if (!properties.audit().enabled()) {
            return;
        }

        log.debug("Creating audit event: eventType={}, entityType={}, entityId={}",
                eventType, entityType, entityId);

        AuditEvent auditEvent = new AuditEvent(
                eventType,
                entityType,
                entityId,
                accountNumber,
                message,
                success
        );

        try {
            AuditEvent savedEvent = auditEventRepository.save(auditEvent);

            log.info("Audit event saved: id={}, eventType={}, success={}",
                    savedEvent.getId(), eventType, success);
        } catch (RuntimeException exception) {
            log.error("Failed to save audit event: eventType={}, entityType={}, entityId={}",
                    eventType, entityType, entityId, exception);

            throw exception;
        }
    }
}