package mikhailov.dev.event;

import java.math.BigDecimal;

public record TransferSuccessEvent(
        Long transferId,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount
) {}
