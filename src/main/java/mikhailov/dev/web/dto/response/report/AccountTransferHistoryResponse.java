package mikhailov.dev.web.dto.response.report;

import mikhailov.dev.domain.enums.TransferDirection;
import mikhailov.dev.domain.enums.TransferStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountTransferHistoryResponse(
        Long transferId,
        TransferDirection direction,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        TransferStatus status,
        String comment,
        Instant createdAt
) {}
