package mikhailov.dev.repository;

import mikhailov.dev.domain.Transfer;
import mikhailov.dev.domain.enums.TransferStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    @EntityGraph(attributePaths = {"fromAccount", "toAccount"})
    @Query("""
            SELECT t
            FROM Transfer t
            WHERE t.fromAccount.id = :accountId
               OR t.toAccount.id = :accountId
            ORDER BY t.createdAt DESC, t.id DESC
            """)
    List<Transfer> findByAccountId(@Param("accountId") Long accountId);

    @EntityGraph(attributePaths = {"fromAccount", "toAccount"})
    List<Transfer> findByFromAccount_IdOrderByCreatedAtDescIdDesc(Long accountId);

    @EntityGraph(attributePaths = {"fromAccount", "toAccount"})
    List<Transfer> findByToAccount_IdOrderByCreatedAtDescIdDesc(Long accountId);

    @EntityGraph(attributePaths = {"fromAccount", "toAccount"})
    List<Transfer> findByStatusOrderByCreatedAtDescIdDesc(TransferStatus status);

    @EntityGraph(attributePaths = {"fromAccount", "toAccount"})
    List<Transfer> findByCommentIsNullOrderByCreatedAtDescIdDesc();

    @EntityGraph(attributePaths = {"fromAccount", "toAccount"})
    List<Transfer> findByAmountGreaterThanOrderByCreatedAtDescIdDesc(BigDecimal minAmount);
}