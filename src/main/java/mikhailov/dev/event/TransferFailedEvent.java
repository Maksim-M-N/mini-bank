package mikhailov.dev.event;

import java.math.BigDecimal;

public record TransferFailedEvent(
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        String reason
) {}
