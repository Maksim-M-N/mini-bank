package mikhailov.dev.web.dto.response.report;

import mikhailov.dev.web.dto.response.AccountResponse;

import java.util.List;

public record ClientAccountsReportResponse(
        Long clientId,
        String clientFullName,
        List<AccountResponse> accounts
) {}
