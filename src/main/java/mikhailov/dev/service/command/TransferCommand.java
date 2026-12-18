package mikhailov.dev.service.command;

import java.math.BigDecimal;

public record TransferCommand(
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        String comment
) {}