package mikhailov.dev.web.dto.response;

import mikhailov.dev.domain.enums.TransferStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        Long id,
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        TransferStatus status,
        String comment,
        Instant createdAt
) {}
