package mikhailov.dev.web.controller;

import lombok.RequiredArgsConstructor;
import mikhailov.dev.service.ReportService;
import mikhailov.dev.web.dto.response.AccountResponse;
import mikhailov.dev.web.dto.response.report.AccountTransferHistoryResponse;
import mikhailov.dev.web.dto.response.report.ClientAccountsReportResponse;
import mikhailov.dev.web.dto.response.report.ClientBalanceSummaryResponse;
import mikhailov.dev.web.dto.response.report.RichClientResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/clients/{clientId}/accounts")
    public ClientAccountsReportResponse getClientAccountsReport(@PathVariable Long clientId) {
        return reportService.getClientAccountsReport(clientId);
    }

    @GetMapping("/accounts/{accountNumber}/history")
    public List<AccountTransferHistoryResponse> getAccountTransferHistory(
            @PathVariable String accountNumber) {
        return reportService.getAccountTransferHistory(accountNumber);
    }

    @GetMapping("/clients/balance-summary")
    public List<ClientBalanceSummaryResponse> getClientBalanceSummary() {
        return reportService.getClientBalanceSummary();
    }

    @GetMapping("/clients/rich")
    public List<RichClientResponse> getRichClients(@RequestParam BigDecimal minTotalBalance) {
        return reportService.getRichClients(minTotalBalance);
    }

    @GetMapping("/accounts/with-transfers")
    public List<AccountResponse> getAccountsWithTransfers() {
        return reportService.getAccountsWithTransfers();
    }
}