package mikhailov.dev.service;

import mikhailov.dev.config.BankProperties;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.Transfer;
import mikhailov.dev.domain.enums.AccountStatus;
import mikhailov.dev.exception.AccountNotFoundException;
import mikhailov.dev.exception.TransferException;
import mikhailov.dev.repository.AccountRepository;
import mikhailov.dev.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TransferService {
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final BankProperties properties;

    public TransferService(AccountRepository accountRepository,
                           TransferRepository transferRepository,
                           BankProperties properties) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.properties = properties;
    }

    @Transactional
    public Transfer transfer(String fromAccountNumber, String toAccountNumber,
                         BigDecimal amount, String comment) {
        if (fromAccountNumber == null || toAccountNumber == null) {
            throw new IllegalArgumentException(
                    "Номера счетов отправителя и получателя не должны быть пустыми");
        }

        validateAmount(amount);

        boolean fromFirst = fromAccountNumber.compareTo(toAccountNumber) <= 0;

        String firstNumber = fromFirst ? fromAccountNumber : toAccountNumber;
        String secondNumber = fromFirst ? toAccountNumber : fromAccountNumber;

        Account firstAccount = findAccount(firstNumber);
        Account secondAccount = findAccount(secondNumber);

        Account fromAccount = fromFirst ? firstAccount : secondAccount;
        Account toAccount = fromFirst ? secondAccount : firstAccount;

        validateTransfer(fromAccount, toAccount, amount);

        BigDecimal newFromBalance = fromAccount.getBalance().subtract(amount);
        BigDecimal newToBalance = toAccount.getBalance().add(amount);

        accountRepository.updateBalance(fromAccount.getId(), newFromBalance);
        accountRepository.updateBalance(toAccount.getId(), newToBalance);

        Transfer transfer = new Transfer(fromAccount, toAccount, amount, comment);

        transfer.markSuccessful();

        return transferRepository.save(transfer);
    }

    public List<Transfer> getTransfersByAccountId(Long accountId) {
        return transferRepository.findByAccountId(accountId);
    }

    public List<Transfer> getOutgoingTransfers(Long accountId) {
        return transferRepository.findOutgoingTransfers(accountId);
    }

    public List<Transfer> getIncomingTransfers(Long accountId) {
        return transferRepository.findIncomingTransfers(accountId);
    }

    public List<Transfer> getSuccessfulTransfers() {
        return transferRepository.findSuccessfulTransfers();
    }

    public List<Transfer> getTransfersWithoutComment() {
        return transferRepository.findTransfersWithoutComment();
    }

    public List<Transfer> getLargeTransfers(BigDecimal minAmount) {
        return transferRepository.findLargeTransfers(minAmount);
    }

    private Account findAccount(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber).orElseThrow(
                () -> new AccountNotFoundException("Счёт с номером " + accountNumber + " не найден"));
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сумма перевода должна быть больше нуля");
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Недопустимая точность суммы перевода");
        }

        if (amount.compareTo(properties.transfer().maxAmount()) > 0) {
            throw new IllegalArgumentException(
                    "Сумма перевода превышает максимально допустимую сумму: "
                            + properties.transfer().maxAmount()
            );
        }
    }

    private void validateTransfer(Account fromAccount, Account toAccount,
                                  BigDecimal amount) {
        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new IllegalArgumentException(
                    "Нельзя выполнить перевод на тот же счёт");
        }

        if (fromAccount.getStatus() != AccountStatus.ACTIVE || toAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new TransferException(
                    "Оба счёта должны быть активными");
        }

        if (amount.compareTo(fromAccount.getBalance()) > 0) {
            throw new TransferException(
                    "Недостаточно средств на счёте отправителя");
        }

        if (properties.transfer().allowSameCurrencyOnly()
                && fromAccount.getCurrencyCode() != toAccount.getCurrencyCode()) {
            throw new TransferException("Переводы между счетами с разными валютами не поддерживаются");
        }
    }
}
