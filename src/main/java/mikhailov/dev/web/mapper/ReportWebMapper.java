package mikhailov.dev.web.mapper;

import lombok.RequiredArgsConstructor;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.Transfer;
import mikhailov.dev.dto.TransferHistoryItem;
import mikhailov.dev.web.dto.response.report.AccountTransferHistoryResponse;
import mikhailov.dev.web.dto.response.report.ClientAccountsReportResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ReportWebMapper {
    private final AccountWebMapper accountWebMapper;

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
            TransferHistoryItem item) {

        Transfer transfer = item.transfer();

        return new AccountTransferHistoryResponse(
                transfer.getId(),
                item.direction(),
                transfer.getFromAccount().getAccountNumber(),
                transfer.getToAccount().getAccountNumber(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getComment(),
                transfer.getCreatedAt()
        );
    }

    public List<AccountTransferHistoryResponse> toTransferHistoryResponseList(
            List<TransferHistoryItem> items) {

        return items.stream()
                .map(this::toTransferHistoryResponse)
                .toList();
    }
}