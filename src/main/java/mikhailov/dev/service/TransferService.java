package mikhailov.dev.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.config.BankProperties;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.Transfer;
import mikhailov.dev.domain.enums.TransferStatus;
import mikhailov.dev.event.TransferFailedEvent;
import mikhailov.dev.event.TransferSuccessEvent;
import mikhailov.dev.exception.AccountNotFoundException;
import mikhailov.dev.exception.TransferException;
import mikhailov.dev.repository.AccountRepository;
import mikhailov.dev.repository.TransferRepository;
import mikhailov.dev.service.command.TransferCommand;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransferService {
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final BankProperties properties;

    @Transactional
    public Transfer transfer(TransferCommand command) {
        log.info("Transfer started: from={}, to={}, amount={}",
                command.fromAccountNumber(),
                command.toAccountNumber(),
                command.amount());

        try {
            return executeTransfer(command);
        } catch (RuntimeException exception) {
            publishFailedEvent(command, exception);
            throw exception;
        }
    }

    public List<Transfer> getTransfersByAccountId(Long accountId) {
        return transferRepository.findByAccountId(accountId);
    }

    public List<Transfer> getOutgoingTransfers(Long accountId) {
        return transferRepository.findByFromAccount_IdOrderByCreatedAtDescIdDesc(accountId);
    }

    public List<Transfer> getIncomingTransfers(Long accountId) {
        return transferRepository.findByToAccount_IdOrderByCreatedAtDescIdDesc(accountId);
    }

    public List<Transfer> getSuccessfulTransfers() {
        return transferRepository.findByStatusOrderByCreatedAtDescIdDesc(
                TransferStatus.SUCCESS);
    }

    public List<Transfer> getTransfersWithoutComment() {
        return transferRepository.findByCommentIsNullOrderByCreatedAtDescIdDesc();
    }

    public List<Transfer> getLargeTransfers(BigDecimal minAmount) {
        return transferRepository.findByAmountGreaterThanOrderByCreatedAtDescIdDesc(
                minAmount);
    }

    private Transfer executeTransfer(TransferCommand command) {
        validateCommand(command);

        LockedAccounts accounts = lockAccounts(
                command.fromAccountNumber(),
                command.toAccountNumber()
        );

        Account fromAccount = accounts.fromAccount();
        Account toAccount = accounts.toAccount();

        validateTransfer(fromAccount, toAccount);

        fromAccount.withdraw(command.amount());
        toAccount.deposit(command.amount());

        Transfer transfer = new Transfer(
                fromAccount,
                toAccount,
                command.amount(),
                command.comment()
        );

        transfer.markSuccessful();

        Transfer savedTransfer = transferRepository.save(transfer);

        publishSuccessEvent(savedTransfer);

        return savedTransfer;
    }

    private LockedAccounts lockAccounts(String fromNumber, String toNumber) {
        boolean fromFirst = fromNumber.compareTo(toNumber) <= 0;

        Account first = lockAccount(fromFirst ? fromNumber : toNumber);
        Account second = lockAccount(fromFirst ? toNumber : fromNumber);

        return fromFirst
                ? new LockedAccounts(first, second)
                : new LockedAccounts(second, first);
    }

    private Account lockAccount(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Счёт с номером " + accountNumber + " не найден"));
    }

    private void validateCommand(TransferCommand command) {
        if (command.fromAccountNumber() == null
                || command.toAccountNumber() == null) {
            throw new IllegalArgumentException(
                    "Номера счетов отправителя и получателя не должны быть пустыми");
        }

        validateAmount(command.amount());
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Сумма перевода должна быть больше нуля");
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Недопустимая точность суммы перевода");
        }

        BigDecimal maxAmount = properties.transfer().maxAmount();

        if (amount.compareTo(maxAmount) > 0) {
            throw new IllegalArgumentException(
                    "Сумма перевода превышает максимально допустимую сумму: "
                            + maxAmount);
        }
    }

    private void validateTransfer(Account fromAccount, Account toAccount) {
        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new IllegalArgumentException(
                    "Нельзя выполнить перевод на тот же счёт");
        }

        if (properties.transfer().allowSameCurrencyOnly()
                && fromAccount.getCurrencyCode() != toAccount.getCurrencyCode()) {
            throw new TransferException(
                    "Переводы между счетами с разными валютами не поддерживаются");
        }
    }

    private void publishSuccessEvent(Transfer transfer) {
        eventPublisher.publishEvent(new TransferSuccessEvent(
                transfer.getId(),
                transfer.getFromAccount().getAccountNumber(),
                transfer.getToAccount().getAccountNumber(),
                transfer.getAmount()
        ));
    }

    private void publishFailedEvent(TransferCommand command,
                                    RuntimeException exception) {
        String reason = getFailureReason(exception);

        log.warn("Transfer failed: from={}, to={}, amount={}, reason={}",
                command.fromAccountNumber(),
                command.toAccountNumber(),
                command.amount(),
                reason);

        eventPublisher.publishEvent(new TransferFailedEvent(
                command.fromAccountNumber(),
                command.toAccountNumber(),
                command.amount(),
                reason
        ));
    }

    private String getFailureReason(RuntimeException exception) {
        return switch (exception) {
            case TransferException e -> e.getMessage();
            case AccountNotFoundException e -> e.getMessage();
            case IllegalArgumentException ignored ->
                    "Некорректные параметры перевода";
            default -> "Внутренняя ошибка при выполнении перевода";
        };
    }

    private record LockedAccounts(
            Account fromAccount,
            Account toAccount
    ) {}
}