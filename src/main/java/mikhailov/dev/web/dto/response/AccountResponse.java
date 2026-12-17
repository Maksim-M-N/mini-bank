package mikhailov.dev.web.dto.response;

import mikhailov.dev.domain.enums.AccountStatus;
import mikhailov.dev.domain.enums.CurrencyCode;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id,
        Long clientId,
        String clientFullName,
        String accountNumber,
        CurrencyCode currency,
        BigDecimal balance,
        AccountStatus status,
        Instant openedAt,
        Instant closedAt
) {}
