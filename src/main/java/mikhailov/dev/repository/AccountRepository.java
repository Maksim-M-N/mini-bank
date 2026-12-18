package mikhailov.dev.repository;

import jakarta.persistence.LockModeType;
import mikhailov.dev.domain.Account;
import mikhailov.dev.domain.enums.AccountStatus;
import mikhailov.dev.domain.enums.CurrencyCode;
import mikhailov.dev.dto.ClientBalanceSummary;
import mikhailov.dev.dto.RichClientSummary;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    @EntityGraph(attributePaths = "client")
    Optional<Account> findByAccountNumber(String accountNumber);

    @EntityGraph(attributePaths = "client")
    List<Account> findAllByClient_IdOrderByIdAsc(Long clientId);

    @EntityGraph(attributePaths = "client")
    List<Account> findByStatusOrderByIdAsc(AccountStatus status);

    @EntityGraph(attributePaths = "client")
    List<Account> findByCurrencyCodeOrderByIdAsc(CurrencyCode currencyCode);

    @EntityGraph(attributePaths = "client")
    List<Account> findByBalanceGreaterThanOrderByIdAsc(BigDecimal amount);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM Account a
            WHERE a.id = :id
            """)
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM Account a
            WHERE a.accountNumber = :accountNumber
            """)
    Optional<Account> findByAccountNumberForUpdate(
            @Param("accountNumber") String accountNumber);

    @Query("""
            SELECT new mikhailov.dev.dto.ClientBalanceSummary(
                c.fullName,
                COUNT(a.id),
                COALESCE(SUM(a.balance), 0),
                ROUND(CAST(AVG(a.balance) AS BigDecimal), 2)
            )
            FROM Client c
            LEFT JOIN c.accounts a
            GROUP BY c.id, c.fullName
            ORDER BY c.id
            """)
    List<ClientBalanceSummary> getClientBalanceSummary();

    @Query("""
        SELECT new mikhailov.dev.dto.RichClientSummary(
            c.fullName,
            COALESCE(SUM(a.balance), 0)
        )
        FROM Client c
        LEFT JOIN c.accounts a
        GROUP BY c.id, c.fullName
        HAVING COALESCE(SUM(a.balance), 0) > :minTotalBalance
        ORDER BY COALESCE(SUM(a.balance), 0) DESC, c.id
        """)
    List<RichClientSummary> getRichClients(
            @Param("minTotalBalance") BigDecimal minTotalBalance);

    @EntityGraph(attributePaths = "client")
    @Query("""
            SELECT a
            FROM Account a
            WHERE EXISTS (
                SELECT 1
                FROM Transfer t
                WHERE t.fromAccount = a OR t.toAccount = a
            )
            ORDER BY a.id
            """)
    List<Account> findAccountsWithTransfers();
}