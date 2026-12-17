package mikhailov.dev.web.dto.response.report;

import java.math.BigDecimal;

public record RichClientResponse(
        String fullName,
        BigDecimal totalBalance
) {}
