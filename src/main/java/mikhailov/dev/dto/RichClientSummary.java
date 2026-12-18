package mikhailov.dev.dto;

import java.math.BigDecimal;

public record RichClientSummary(
        String fullName,
        BigDecimal totalBalance
) {}