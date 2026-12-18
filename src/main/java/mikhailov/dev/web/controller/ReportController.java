package mikhailov.dev.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.domain.Account;
import mikhailov.dev.dto.ClientBalanceSummary;
import mikhailov.dev.dto.RichClientSummary;
import mikhailov.dev.dto.TransferHistoryItem;
import mikhailov.dev.service.ReportService;
import mikhailov.dev.web.dto.response.AccountResponse;
import mikhailov.dev.web.dto.response.report.AccountTransferHistoryResponse;
import mikhailov.dev.web.dto.response.report.ClientAccountsReportResponse;
import mikhailov.dev.web.mapper.AccountWebMapper;
import mikhailov.dev.web.mapper.ReportWebMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ReportWebMapper reportWebMapper;
    private final AccountWebMapper accountWebMapper;

    @GetMapping("/clients/{clientId}/accounts")
    public ClientAccountsReportResponse getClientAccountsReport(
            @PathVariable Long clientId) {

        log.debug("GET /api/v1/reports/clients/{}/accounts", clientId);

        List<Account> accounts = reportService.getClientAccountsReport(clientId);

        return reportWebMapper.toClientAccountsReportResponse(clientId, accounts);
    }

    @GetMapping("/accounts/{accountNumber}/history")
    public List<AccountTransferHistoryResponse> getAccountTransferHistory(
            @PathVariable String accountNumber) {

        log.debug("GET /api/v1/reports/accounts/{}/history", accountNumber);

        List<TransferHistoryItem> history =
                reportService.getAccountTransferHistory(accountNumber);

        return reportWebMapper.toTransferHistoryResponseList(history);
    }

    @GetMapping("/clients/balance-summary")
    public List<ClientBalanceSummary> getClientBalanceSummary() {
        log.debug("GET /api/v1/reports/clients/balance-summary");

        return reportService.getClientBalanceSummary();
    }

    @GetMapping("/clients/rich")
    public List<RichClientSummary> getRichClients(
            @RequestParam BigDecimal minTotalBalance) {

        log.debug("GET /api/v1/reports/clients/rich minTotalBalance={}",
                minTotalBalance);

        return reportService.getRichClients(minTotalBalance);
    }

    @GetMapping("/accounts/with-transfers")
    public List<AccountResponse> getAccountsWithTransfers() {
        log.debug("GET /api/v1/reports/accounts/with-transfers");

        return accountWebMapper.toResponseList(
                reportService.getAccountsWithTransfers());
    }
}