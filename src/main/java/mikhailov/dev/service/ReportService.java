package mikhailov.dev.service;

import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.Transfer;
import mikhailov.dev.domain.enums.TransferDirection;
import mikhailov.dev.dto.ClientBalanceSummary;
import mikhailov.dev.exception.AccountNotFoundException;
import mikhailov.dev.repository.AccountRepository;
import mikhailov.dev.repository.TransferRepository;
import mikhailov.dev.web.dto.response.AccountResponse;
import mikhailov.dev.web.dto.response.report.AccountTransferHistoryResponse;
import mikhailov.dev.web.dto.response.report.ClientAccountsReportResponse;
import mikhailov.dev.web.dto.response.report.ClientBalanceSummaryResponse;
import mikhailov.dev.web.dto.response.report.RichClientResponse;
import mikhailov.dev.web.mapper.ReportWebMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@Transactional(readOnly = true)
public class ReportService {
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final ReportWebMapper reportWebMapper;

    public ReportService(AccountRepository accountRepository,
                         TransferRepository transferRepository,
                         ReportWebMapper reportWebMapper) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.reportWebMapper = reportWebMapper;
    }

    public ClientAccountsReportResponse getClientAccountsReport(Long clientId) {
        log.info("Generating client accounts report clientId={}", clientId);

        List<Account> accounts = accountRepository.findAllByClientId(clientId);

        return reportWebMapper.toClientAccountsReportResponse(clientId, accounts);
    }

    public List<AccountTransferHistoryResponse> getAccountTransferHistory(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Счёт с номером " + accountNumber + " не найден"));

        log.info("Generating transfer history: accountNumber={}", accountNumber);

        return transferRepository.findByAccountId(account.getId())
                .stream()
                .map(transfer -> {
                    TransferDirection direction = transfer.getFromAccount().getId().equals(account.getId())
                            ? TransferDirection.OUTGOING
                            : TransferDirection.INCOMING;

                    return reportWebMapper.toTransferHistoryResponse(transfer, direction);
                })
                .toList();
    }

    public List<ClientBalanceSummaryResponse> getClientBalanceSummary() {
        log.info("Generating client balance summary");

        return accountRepository.getClientBalanceSummary()
                .stream()
                .map(reportWebMapper::toBalanceSummaryResponse)
                .toList();
    }

    public List<RichClientResponse> getRichClients(BigDecimal minTotalBalance) {
        log.info("Generating rich clients report minTotalBalance={}", minTotalBalance);

        return accountRepository.getRichClients(minTotalBalance)
                .stream()
                .map(reportWebMapper::toRichClientResponse)
                .toList();
    }

    public List<AccountResponse> getAccountsWithTransfers() {
        log.info("Generating accounts with transfers report");

        List<Account> accounts = accountRepository.findAccountsWithTransfers();

        return reportWebMapper.toAccountResponseList(accounts);
    }

    public void printClientAccountsReport(Long clientId) {
        List<Account> accounts = accountRepository.findAllByClientId(clientId);

        if (accounts.isEmpty()) {
            System.out.println("У клиента с ID: " + clientId + " нет счетов или клиент не найден");
            return;
        }

        String clientName = accounts.getFirst().getClient().getFullName();

        System.out.println("Клиент: " + clientName);
        System.out.println("Список счетов:");

        for (Account account : accounts) {
            System.out.println("Номер счёта: " + account.getAccountNumber());
            System.out.println("Валюта: " + account.getCurrencyCode());
            System.out.println("Баланс: " + account.getBalance());
            System.out.println("Статус: " + account.getStatus());
            System.out.println("-------------------------");
        }
    }

    public void printAccountTransferHistory(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(
                () -> new AccountNotFoundException("Счёт с ID: " + accountNumber + " не найден"));

        List<Transfer> transfers = transferRepository.findByAccountId(account.getId());

        if (transfers.isEmpty()) {
            System.out.println("История переводов пуста");
            return;
        }

        System.out.println("История переводов по счёту: " + accountNumber);

        for (Transfer transfer : transfers) {
            TransferDirection direction = transfer.getFromAccount().getId().equals(account.getId())
                    ? TransferDirection.OUTGOING
                    : TransferDirection.INCOMING;

            System.out.println("Дата: " + transfer.getCreatedAt());
            System.out.println("Направление: " + direction);
            System.out.println("Отправитель: " + transfer.getFromAccount().getAccountNumber());
            System.out.println("Получатель: " + transfer.getToAccount().getAccountNumber());
            System.out.println("Сумма: " + transfer.getAmount());
            System.out.println("Статус: " + transfer.getStatus());
            System.out.println("Комментарий: " + transfer.getComment());
            System.out.println("-------------------------");
        }
    }

    public void printClientBalanceSummary() {
        List<ClientBalanceSummary> summaries =
                accountRepository.getClientBalanceSummary();

        if (summaries.isEmpty()) {
            System.out.println("Данные о клиентах отсутствуют");
            return;
        }

        for (ClientBalanceSummary summary : summaries) {
            System.out.println("Клиент: " + summary.fullName());
            System.out.println("Количество счетов: " + summary.accountCount());
            System.out.println("Общий баланс: " + summary.totalBalance());

            System.out.println("Средний баланс: " +
                    (summary.averageBalance() != null
                            ? summary.averageBalance()
                            : "—"));

            System.out.println("-------------------------");
        }
    }

    public void printRichClients(BigDecimal minTotalBalance) {
        List<ClientBalanceSummary> clients =
                accountRepository.getRichClients(minTotalBalance);

        if (clients.isEmpty()) {
            System.out.println("Клиентов с балансом выше " + minTotalBalance + " не найдено");
            return;
        }

        for (ClientBalanceSummary client : clients) {
            System.out.println("Клиент: " + client.fullName());
            System.out.println("Общий баланс: " + client.totalBalance());
            System.out.println("-------------------------");
        }
    }

    public void printAccountsWithTransfers() {
        List<Account> accounts = accountRepository.findAccountsWithTransfers();

        if (accounts.isEmpty()) {
            System.out.println("Счета с переводами не найдены");
            return;
        }

        for (Account account : accounts) {
            System.out.println("Клиент: " + account.getClient().getFullName());
            System.out.println("Номер счёта: " + account.getAccountNumber());
            System.out.println("Валюта: " + account.getCurrencyCode());
            System.out.println("Баланс: " + account.getBalance());
            System.out.println("Статус: " + account.getStatus());
            System.out.println("-------------------------");
        }
    }
}
