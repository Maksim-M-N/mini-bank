package mikhailov.dev.web.dto.response.report;

import java.math.BigDecimal;

public record ClientBalanceSummaryResponse(
        String fullName,
        Long accountCount,
        BigDecimal totalBalance,
        BigDecimal averageBalance
) {}
