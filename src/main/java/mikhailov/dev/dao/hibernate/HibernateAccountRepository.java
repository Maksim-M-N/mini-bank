package mikhailov.dev.dao.hibernate;

import jakarta.persistence.LockModeType;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.enums.AccountStatus;
import mikhailov.dev.domain.enums.CurrencyCode;
import mikhailov.dev.dto.ClientBalanceSummary;
import mikhailov.dev.exception.AccountNotFoundException;
import mikhailov.dev.repository.AccountRepository;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class HibernateAccountRepository implements AccountRepository {
    private final HibernateSessionExecutor executor;

    public HibernateAccountRepository(HibernateSessionExecutor executor) {
        this.executor = executor;
    }

    public HibernateAccountRepository(SessionFactory sessionFactory) {
        this(new HibernateSessionExecutor(sessionFactory));
    }

    public HibernateAccountRepository(SessionFactory sessionFactory, Session session) {
        this(new HibernateSessionExecutor(sessionFactory, session));
    }

    @Override
    public Optional<Account> findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID счёта не должен быть null");
        }

        return executor.executeQuery((session) -> session.createSelectionQuery(
                        "FROM Account a JOIN FETCH a.client WHERE a.id = :id", Account.class)
                .setParameter("id", id)
                .uniqueResultOptional());
    }

    @Override
    public Optional<Account> findByIdForUpdate(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID счёта не должен быть null");
        }

        return executor.executeInExistingTransaction(session ->
                Optional.ofNullable(session.find(Account.class, id, LockModeType.PESSIMISTIC_WRITE)));
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return executor.executeQuery(session -> session.createSelectionQuery(
                "FROM Account a JOIN FETCH a.client WHERE a.accountNumber = :number ", Account.class)
                .setParameter("number", accountNumber)
                .uniqueResultOptional());
    }

    @Override
    public Optional<Account> findByAccountNumberForUpdate(String accountNumber) {
        return executor.executeInExistingTransaction(session -> session.createSelectionQuery(
                "FROM Account a WHERE a.accountNumber = :number",
                Account.class)
                .setParameter("number", accountNumber)
                .setHibernateLockMode(LockMode.PESSIMISTIC_WRITE)
                .uniqueResultOptional());
    }

    @Override
    public List<Account> findAllByClientId(Long clientId) {
        return executor.executeQuery(session -> session.createSelectionQuery(
                "FROM Account a JOIN FETCH a.client WHERE a.client.id = :clientId ORDER BY a.id",
                Account.class)
                .setParameter("clientId", clientId)
                .getResultList());
    }

    @Override
    public List<Account> findActiveAccounts() {
        return executor.executeQuery((session) -> session.createSelectionQuery(
                "FROM Account a JOIN FETCH a.client WHERE a.status = :status ORDER BY a.id", Account.class)
                .setParameter("status", AccountStatus.ACTIVE)
                .getResultList());
    }

    @Override
    public List<Account> findAccountsWithBalanceGreaterThan(BigDecimal amount) {
        return executor.executeQuery(session -> session.createSelectionQuery(
                "FROM Account a JOIN FETCH a.client WHERE a.balance > :amount ORDER BY a.id",
                Account.class)
                .setParameter("amount", amount)
                .getResultList());
    }

    @Override
    public List<Account> findAccountsByCurrency(CurrencyCode currency) {
        return executor.executeQuery(session -> session.createSelectionQuery(
                "FROM Account a JOIN FETCH a.client WHERE a.currencyCode = :currency ORDER BY a.id",
                Account.class)
                .setParameter("currency", currency)
                .getResultList());
    }

    @Override
    public List<Account> findBlockedAccounts() {
        return executor.executeQuery(session -> session.createSelectionQuery(
                "FROM Account a JOIN FETCH a.client WHERE a.status = :status ORDER BY a.id",
                Account.class)
                .setParameter("status", AccountStatus.BLOCKED)
                .getResultList());
    }

    @Override
    public void updateBalance(Long accountId, BigDecimal newBalance) {
        executor.executeInTransaction(session ->
                executeBalanceUpdate(session, accountId, newBalance));
    }

    @Override
    public void updateStatus(Long accountId, AccountStatus status) {
        executor.executeInTransaction((session) ->
                executeStatusUpdate(session, accountId, status));
    }

    @Override
    public List<ClientBalanceSummary> getClientBalanceSummary() {
        return executor.executeQuery(session -> session.createSelectionQuery("""
                SELECT c.fullName,
                       COUNT(a.id),
                       COALESCE(SUM(a.balance), 0),
                       ROUND(CAST(AVG(a.balance) AS BigDecimal), 2)
                FROM Client c
                LEFT JOIN c.accounts a
                GROUP BY c.id, c.fullName
                ORDER BY c.id
                """, ClientBalanceSummary.class)
                .getResultList());
    }

    @Override
    public List<ClientBalanceSummary> getRichClients(BigDecimal minTotalBalance) {
        return executor.executeQuery(session -> session.createSelectionQuery("""
                SELECT c.fullName,
                       COUNT(a.id),
                       COALESCE(SUM(a.balance), 0),
                       ROUND(CAST(AVG(a.balance) AS BigDecimal), 2)
                FROM Client c
                LEFT JOIN c.accounts a
                GROUP BY c.id, c.fullName
                HAVING COALESCE(SUM(a.balance), 0) > :minTotalBalance
                ORDER BY COALESCE(SUM(a.balance), 0) DESC, c.id
                """, ClientBalanceSummary.class)
                .setParameter("minTotalBalance", minTotalBalance)
                .getResultList());
    }

    @Override
    public List<Account> findAccountsWithTransfers() {
        return executor.executeQuery(session -> session.createSelectionQuery("""
                    FROM Account a
                    JOIN FETCH a.client
                    WHERE EXISTS (
                        FROM Transfer t
                        WHERE t.fromAccount = a OR t.toAccount = a
                    )
                    ORDER BY a.id
                    """, Account.class)
                .getResultList());
    }


    private void executeBalanceUpdate(Session session, Long accountId,
                                      BigDecimal newBalance) {
        Account account = session.find(Account.class, accountId);

        if (account == null) {
            throw new AccountNotFoundException("Счёт с указанным ID не найден");
        }

        account.changeBalance(newBalance);
    }

    private void executeStatusUpdate(Session session, Long accountId, AccountStatus status) {
        Account account = session.find(Account.class, accountId, LockModeType.PESSIMISTIC_WRITE);

        if (account == null) {
            throw new AccountNotFoundException("Счёт с указанным ID не найден");
        }

        account.changeStatus(status);
    }
}
