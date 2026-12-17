package mikhailov.dev.web.mapper;

import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.Transfer;
import mikhailov.dev.domain.enums.TransferDirection;
import mikhailov.dev.dto.ClientBalanceSummary;
import mikhailov.dev.web.dto.response.AccountResponse;
import mikhailov.dev.web.dto.response.report.AccountTransferHistoryResponse;
import mikhailov.dev.web.dto.response.report.ClientAccountsReportResponse;
import mikhailov.dev.web.dto.response.report.ClientBalanceSummaryResponse;
import mikhailov.dev.web.dto.response.report.RichClientResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ReportWebMapper {
    private final AccountWebMapper accountWebMapper;

    public ReportWebMapper(AccountWebMapper accountWebMapper) {
        this.accountWebMapper = accountWebMapper;
    }

    public ClientAccountsReportResponse toClientAccountsReportResponse(
            Long clientId, List<Account> accounts) {

        String clientFullName = accounts.isEmpty()
                ? null
                : accounts.getFirst().getClient().getFullName();

        return new ClientAccountsReportResponse(
                clientId,
                clientFullName,
                accountWebMapper.toResponseList(accounts)
        );
    }

    public AccountTransferHistoryResponse toTransferHistoryResponse(
            Transfer transfer, TransferDirection direction) {

        return new AccountTransferHistoryResponse(
                transfer.getId(),
                direction,
                transfer.getFromAccount().getAccountNumber(),
                transfer.getToAccount().getAccountNumber(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getComment(),
                transfer.getCreatedAt()
        );
    }

    public ClientBalanceSummaryResponse toBalanceSummaryResponse(
            ClientBalanceSummary summary) {

        return new ClientBalanceSummaryResponse(
                summary.fullName(),
                summary.accountCount(),
                summary.totalBalance(),
                summary.averageBalance()
        );
    }

    public RichClientResponse toRichClientResponse(ClientBalanceSummary summary) {
        return new RichClientResponse(
                summary.fullName(),
                summary.totalBalance()
        );
    }

    public List<AccountResponse> toAccountResponseList(List<Account> accounts) {
        return accountWebMapper.toResponseList(accounts);
    }
}
