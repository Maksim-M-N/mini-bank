package mikhailov.dev.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.enums.AccountStatus;
import mikhailov.dev.domain.enums.CurrencyCode;
import mikhailov.dev.event.AccountStatusChangedEvent;
import mikhailov.dev.exception.AccountNotFoundException;
import mikhailov.dev.repository.AccountRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {
    private final ApplicationEventPublisher eventPublisher;
    private final AccountRepository accountRepository;

    public Account getByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Счёт с номером " + accountNumber + " не найден"));
    }

    public List<Account> getAccountsByClientId(Long clientId) {
        return accountRepository.findAllByClient_IdOrderByIdAsc(clientId);
    }

    public List<Account> getActiveAccounts() {
        return accountRepository.findByStatusOrderByIdAsc(AccountStatus.ACTIVE);
    }

    public List<Account> getBlockedAccounts() {
        return accountRepository.findByStatusOrderByIdAsc(AccountStatus.BLOCKED);
    }

    public List<Account> getAccountsByCurrency(CurrencyCode currency) {
        return accountRepository.findByCurrencyCodeOrderByIdAsc(currency);
    }

    public List<Account> getAccountsWithBalanceGreaterThan(BigDecimal amount) {
        return accountRepository.findByBalanceGreaterThanOrderByIdAsc(amount);
    }

    @Transactional
    public void updateStatus(Long accountId, AccountStatus status) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Счёт с ID " + accountId + " не найден"));

        AccountStatus oldStatus = account.getStatus();

        if (oldStatus == status) {
            log.debug("Skipping unchanged account status accountId={} status={}",
                    accountId, status);
            return;
        }

        account.changeStatus(status);

        AccountStatusChangedEvent event = new AccountStatusChangedEvent(
                account.getId(),
                account.getAccountNumber(),
                oldStatus,
                account.getStatus()
        );

        eventPublisher.publishEvent(event);
    }
}