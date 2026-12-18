package mikhailov.dev.domain;

import mikhailov.dev.domain.enums.AccountStatus;
import mikhailov.dev.domain.enums.CurrencyCode;
import mikhailov.dev.exception.AccountStatusException;
import mikhailov.dev.exception.TransferException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {
    private final Account account = new Account(
            "1001", CurrencyCode.RUB, new Client("Иван Иванов", "79990000001"));

    @Test
    void canWithdrawEntireBalanceAndCloseAccount() {
        account.deposit(new BigDecimal("125.50"));
        account.withdraw(new BigDecimal("125.50"));
        account.changeStatus(AccountStatus.CLOSED);

        assertThat(account.getBalance()).isZero();
        assertThat(account.getStatus()).isEqualTo(AccountStatus.CLOSED);
        assertThat(account.getClosedAt()).isNotNull();
    }

    @Test
    void cannotCloseAccountWithMoney() {
        account.deposit(new BigDecimal("0.01"));

        assertThatThrownBy(() -> account.changeStatus(AccountStatus.CLOSED))
                .isInstanceOf(AccountStatusException.class);

        assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(account.getClosedAt()).isNull();
        assertThat(account.getBalance()).isEqualByComparingTo("0.01");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "0.001"})
    void rejectsInvalidAmountsWithoutChangingBalance(String value) {
        account.deposit(BigDecimal.TEN);
        BigDecimal amount = new BigDecimal(value);

        assertThatThrownBy(() -> account.withdraw(amount))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> account.deposit(amount))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(account.getBalance()).isEqualByComparingTo("10");
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"BLOCKED", "CLOSED"})
    void cannotDepositIntoInactiveAccount(AccountStatus status) {
        account.changeStatus(status);

        assertThatThrownBy(() -> account.deposit(BigDecimal.ONE))
                .isInstanceOf(TransferException.class);

        assertThat(account.getBalance()).isZero();
    }
}
