package mikhailov.dev.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.domain.enums.AuditEventType;
import mikhailov.dev.event.TransferFailedEvent;
import mikhailov.dev.event.TransferSuccessEvent;
import mikhailov.dev.service.AuditService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransferEventListener {
    private final AuditService auditService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTransferSuccess(TransferSuccessEvent event) {
        log.info("Transfer completed successfully: from={}, to={}, amount={}",
                event.fromAccountNumber(), event.toAccountNumber(), event.amount());

        String message = "Успешный перевод со счёта %s на счёт %s на сумму %s"
                .formatted(
                        event.fromAccountNumber(),
                        event.toAccountNumber(),
                        event.amount()
                );

        auditService.saveSuccessEvent(
                AuditEventType.TRANSFER_SUCCESS,
                "TRANSFER",
                event.transferId(),
                event.fromAccountNumber(),
                message
        );
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void handleTransferFailed(TransferFailedEvent event) {
        String message = "Неуспешный перевод со счёта %s на счёт %s на сумму %s. Причина: %s"
                .formatted(
                        event.fromAccountNumber(),
                        event.toAccountNumber(),
                        event.amount(),
                        event.reason()
                );

        auditService.saveFailedEvent(
                AuditEventType.TRANSFER_FAILED,
                "TRANSFER",
                null,
                event.fromAccountNumber(),
                message
        );
    }
}