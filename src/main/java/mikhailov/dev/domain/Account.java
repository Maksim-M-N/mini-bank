package mikhailov.dev.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import mikhailov.dev.domain.enums.AccountStatus;
import mikhailov.dev.domain.enums.CurrencyCode;
import mikhailov.dev.exception.AccountStatusException;
import mikhailov.dev.exception.TransferException;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Table(name = "accounts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", unique = true, nullable = false, length = 34)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 3)
    private CurrencyCode currencyCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "opened_at", nullable = false, updatable = false)
    private Instant openedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    public Account(String accountNumber, CurrencyCode currencyCode, Client client) {
        this.accountNumber = accountNumber;
        this.currencyCode = currencyCode;
        this.client = client;
    }

    public void withdraw(BigDecimal amount) {
        validateOperation(amount);

        if (amount.compareTo(balance) > 0) {
            throw new TransferException(
                    "Недостаточно средств на счёте отправителя");
        }

        balance = balance.subtract(amount);
    }

    public void deposit(BigDecimal amount) {
        validateOperation(amount);

        balance = balance.add(amount);
    }

    public void changeStatus(AccountStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Статус счёта не может быть null");
        }

        if (status == newStatus) {
            return;
        }

        switch (newStatus) {
            case CLOSED -> closeAccount();
            case ACTIVE, BLOCKED -> {
                status = newStatus;
                closedAt = null;
            }
        }
    }

    private void closeAccount() {
        if (balance.signum() != 0) {
            throw new AccountStatusException(
                    "Невозможно закрыть счёт с ненулевым балансом");
        }

        status = AccountStatus.CLOSED;
        closedAt = Instant.now();
    }

    private void validateOperation(BigDecimal amount) {
        if (status != AccountStatus.ACTIVE) {
            throw new TransferException("Счёт должен быть активным");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Сумма операции должна быть больше нуля");
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Недопустимая точность суммы операции");
        }
    }
}