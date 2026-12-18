package mikhailov.dev.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
                event.fromAccountNumber(),
                event.toAccountNumber(),
                event.amount());

        auditService.saveTransferSuccess(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void handleTransferFailed(TransferFailedEvent event) {
        auditService.saveTransferFailure(event);
    }
}