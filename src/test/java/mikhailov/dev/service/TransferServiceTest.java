package mikhailov.dev.service;

import mikhailov.dev.config.BankProperties;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.Client;
import mikhailov.dev.domain.Transfer;
import mikhailov.dev.domain.enums.CurrencyCode;
import mikhailov.dev.domain.enums.TransferStatus;
import mikhailov.dev.event.TransferFailedEvent;
import mikhailov.dev.event.TransferSuccessEvent;
import mikhailov.dev.exception.TransferException;
import mikhailov.dev.repository.AccountRepository;
import mikhailov.dev.repository.TransferRepository;
import mikhailov.dev.service.command.TransferCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TransferServiceTest {
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final TransferRepository transfers = mock(TransferRepository.class);
    private final List<Object> events = new ArrayList<>();
    private final BankProperties properties = new BankProperties(
            new BankProperties.Transfer(new BigDecimal("100.00"), true),
            new BankProperties.Audit(true));
    private final TransferService service =
            new TransferService(accounts, transfers, events::add, properties);

    @ParameterizedTest
    @CsvSource({"1, 2", "2, 1"})
    void locksInNumberOrderAndTransfersInRequestedDirection(long fromId, long toId) {
        Account sender = existingAccount(fromId, CurrencyCode.RUB);
        Account recipient = existingAccount(toId, CurrencyCode.RUB);
        sender.deposit(new BigDecimal("120.50"));
        recipient.deposit(new BigDecimal("5.00"));
        BigDecimal amount = new BigDecimal("100.00");
        TransferCommand command = new TransferCommand(
                sender.getAccountNumber(), recipient.getAccountNumber(), amount, "Возврат долга");
        when(transfers.save(any(Transfer.class))).thenAnswer(invocation -> {
            Transfer transfer = invocation.getArgument(0);
            ReflectionTestUtils.setField(transfer, "id", 42L);
            return transfer;
        });

        Transfer saved = service.transfer(command);

        InOrder order = inOrder(accounts, transfers);
        order.verify(accounts).findByAccountNumberForUpdate("1");
        order.verify(accounts).findByAccountNumberForUpdate("2");
        order.verify(transfers).save(saved);
        assertThat(sender.getBalance()).isEqualByComparingTo("20.50");
        assertThat(recipient.getBalance()).isEqualByComparingTo("105.00");
        assertThat(saved.getFromAccount()).isSameAs(sender);
        assertThat(saved.getToAccount()).isSameAs(recipient);
        assertThat(saved.getStatus()).isEqualTo(TransferStatus.SUCCESS);
        assertThat(saved.getComment()).isEqualTo(command.comment());
        assertThat(events).containsExactly(new TransferSuccessEvent(
                42L, command.fromAccountNumber(), command.toAccountNumber(), amount));
    }

    @Test
    void rejectsAmountAboveConfiguredLimitBeforeLockingAccounts() {
        TransferCommand command = new TransferCommand("1", "2", new BigDecimal("100.01"), null);

        assertThatThrownBy(() -> service.transfer(command))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(accounts, transfers);
        assertThat(events).singleElement().isInstanceOf(TransferFailedEvent.class);
    }

    @Test
    void rejectsInsufficientFundsAndPublishesOnlyFailure() {
        Account sender = existingAccount(1L, CurrencyCode.RUB);
        Account recipient = existingAccount(2L, CurrencyCode.RUB);
        sender.deposit(new BigDecimal("9.99"));
        TransferCommand command = new TransferCommand("1", "2", BigDecimal.TEN, null);

        assertThatThrownBy(() -> service.transfer(command))
                .isInstanceOf(TransferException.class);

        assertThat(sender.getBalance()).isEqualByComparingTo("9.99");
        assertThat(recipient.getBalance()).isZero();
        verifyNoInteractions(transfers);
        assertThat(events).containsExactly(new TransferFailedEvent(
                "1", "2", BigDecimal.TEN, "Недостаточно средств на счёте отправителя"));
    }

    @Test
    void rejectsDifferentCurrenciesBeforeDebitingSender() {
        Account sender = existingAccount(1L, CurrencyCode.RUB);
        Account recipient = existingAccount(2L, CurrencyCode.USD);
        sender.deposit(BigDecimal.TEN);

        assertThatThrownBy(() -> service.transfer(new TransferCommand("1", "2", BigDecimal.ONE, null)))
                .isInstanceOf(TransferException.class);

        assertThat(sender.getBalance()).isEqualByComparingTo("10");
        assertThat(recipient.getBalance()).isZero();
        verifyNoInteractions(transfers);
    }

    @Test
    void rejectsTransferToSameAccount() {
        Account account = existingAccount(1L, CurrencyCode.RUB);
        account.deposit(BigDecimal.TEN);

        assertThatThrownBy(() -> service.transfer(new TransferCommand("1", "1", BigDecimal.ONE, null)))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(account.getBalance()).isEqualByComparingTo("10");
        verifyNoInteractions(transfers);
    }

    private Account existingAccount(long id, CurrencyCode currency) {
        String number = Long.toString(id);
        Account account = new Account(number, currency, new Client("Иван Иванов", "79990000001"));
        // В приложении идентификатор присваивает БД.
        ReflectionTestUtils.setField(account, "id", id);
        when(accounts.findByAccountNumberForUpdate(number)).thenReturn(Optional.of(account));
        return account;
    }
}
