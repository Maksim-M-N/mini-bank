package mikhailov.dev.event;

import mikhailov.dev.domain.enums.AccountStatus;

public record AccountStatusChangedEvent(
        Long accountId,
        String accountNumber,
        AccountStatus oldStatus,
        AccountStatus newStatus
) {}
