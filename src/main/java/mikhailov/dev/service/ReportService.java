package mikhailov.dev.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.Transfer;
import mikhailov.dev.domain.enums.TransferDirection;
import mikhailov.dev.dto.ClientBalanceSummary;
import mikhailov.dev.dto.RichClientSummary;
import mikhailov.dev.dto.TransferHistoryItem;
import mikhailov.dev.exception.AccountNotFoundException;
import mikhailov.dev.repository.AccountRepository;
import mikhailov.dev.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public List<Account> getClientAccountsReport(Long clientId) {
        log.info("Generating client accounts report clientId={}", clientId);

        return accountRepository.findAllByClient_IdOrderByIdAsc(clientId);
    }

    public List<TransferHistoryItem> getAccountTransferHistory(
            String accountNumber) {

        log.info("Generating transfer history: accountNumber={}", accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Счёт с номером " + accountNumber + " не найден"));

        return transferRepository.findByAccountId(account.getId())
                .stream()
                .map(transfer -> new TransferHistoryItem(
                        transfer,
                        determineDirection(transfer, account.getId())
                ))
                .toList();
    }

    public List<ClientBalanceSummary> getClientBalanceSummary() {
        log.info("Generating client balance summary");

        return accountRepository.getClientBalanceSummary();
    }

    public List<RichClientSummary> getRichClients(BigDecimal minTotalBalance) {
        log.info("Generating rich clients report minTotalBalance={}",
                minTotalBalance);

        return accountRepository.getRichClients(minTotalBalance);
    }

    public List<Account> getAccountsWithTransfers() {
        log.info("Generating accounts with transfers report");

        return accountRepository.findAccountsWithTransfers();
    }

    private TransferDirection determineDirection(Transfer transfer, Long accountId) {
        return transfer.getFromAccount().getId().equals(accountId)
                ? TransferDirection.OUTGOING
                : TransferDirection.INCOMING;
    }
}