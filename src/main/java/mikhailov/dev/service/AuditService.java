package mikhailov.dev.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.config.BankProperties;
import mikhailov.dev.domain.AuditEvent;
import mikhailov.dev.domain.enums.AuditEventType;
import mikhailov.dev.event.AccountStatusChangedEvent;
import mikhailov.dev.event.TransferFailedEvent;
import mikhailov.dev.event.TransferSuccessEvent;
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
        return auditEventRepository.findByAccountNumberOrderByCreatedAtDesc(
                accountNumber);
    }

    public List<AuditEvent> findByEventType(AuditEventType eventType) {
        return auditEventRepository.findByEventTypeOrderByCreatedAtDesc(
                eventType);
    }

    public List<AuditEvent> findFailedEvents() {
        return auditEventRepository.findBySuccessFalseOrderByCreatedAtDesc();
    }

    public Page<AuditEvent> findAll(Pageable pageable) {
        return auditEventRepository.findAllByOrderByCreatedAtDescIdDesc(pageable);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveTransferSuccess(TransferSuccessEvent event) {
        String message = "Успешный перевод со счёта %s на счёт %s на сумму %s"
                .formatted(
                        event.fromAccountNumber(),
                        event.toAccountNumber(),
                        event.amount()
                );

        saveEvent(new AuditEvent(
                AuditEventType.TRANSFER_SUCCESS,
                "TRANSFER",
                event.transferId(),
                event.fromAccountNumber(),
                message,
                true
        ));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveTransferFailure(TransferFailedEvent event) {
        String message = "Неуспешный перевод со счёта %s на счёт %s на сумму %s. Причина: %s"
                .formatted(
                        event.fromAccountNumber(),
                        event.toAccountNumber(),
                        event.amount(),
                        event.reason()
                );

        saveEvent(new AuditEvent(
                AuditEventType.TRANSFER_FAILED,
                "TRANSFER",
                null,
                event.fromAccountNumber(),
                message,
                false
        ));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAccountStatusChange(AccountStatusChangedEvent event) {
        String message = "Статус счёта изменён с %s на %s"
                .formatted(event.oldStatus(), event.newStatus());

        saveEvent(new AuditEvent(
                AuditEventType.ACCOUNT_STATUS_CHANGED,
                "ACCOUNT",
                event.accountId(),
                event.accountNumber(),
                message,
                true
        ));
    }

    private void saveEvent(AuditEvent event) {
        if (!properties.audit().enabled()) {
            return;
        }

        log.debug("Creating audit event: eventType={}, entityId={}",
                event.getEventType(), event.getEntityId());

        try {
            AuditEvent savedEvent = auditEventRepository.save(event);

            log.info("Audit event saved: id={}, eventType={}, success={}",
                    savedEvent.getId(),
                    savedEvent.getEventType(),
                    savedEvent.isSuccess());

        } catch (RuntimeException exception) {
            log.error("Failed to save audit event: eventType={}, entityId={}",
                    event.getEventType(), event.getEntityId(), exception);

            throw exception;
        }
    }
}