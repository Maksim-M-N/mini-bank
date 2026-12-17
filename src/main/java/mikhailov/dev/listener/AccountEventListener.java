package mikhailov.dev.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.domain.enums.AuditEventType;
import mikhailov.dev.event.AccountStatusChangedEvent;
import mikhailov.dev.service.AuditService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountEventListener {
    private final AuditService auditService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAccountStatusChanged(AccountStatusChangedEvent event) {
        log.info("Account status changed: accountNumber={}, from={}, to={}",
                event.accountNumber(), event.oldStatus(), event.newStatus());

        String message = "Статус счёта изменён с %s на %s"
                .formatted(event.oldStatus(), event.newStatus());

        auditService.saveSuccessEvent(
                AuditEventType.ACCOUNT_STATUS_CHANGED,
                "ACCOUNT",
                event.accountId(),
                event.accountNumber(),
                message
        );
    }
}
