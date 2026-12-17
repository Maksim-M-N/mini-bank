package mikhailov.dev.repository;

import mikhailov.dev.domain.AuditEvent;
import mikhailov.dev.domain.enums.AuditEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
    List<AuditEvent> findByAccountNumberOrderByCreatedAtDesc(String accountNumber);
    List<AuditEvent> findByEventTypeOrderByCreatedAtDesc(AuditEventType auditEventType);
    List<AuditEvent> findBySuccessFalseOrderByCreatedAtDesc();
    Page<AuditEvent> findAllByOrderByCreatedAtDesc(Pageable pageable);
    @Query("""
        SELECT a
        FROM AuditEvent a
        WHERE a.createdAt >= :from
        ORDER BY a.createdAt DESC
        """)
    List<AuditEvent> findRecentEvents(Instant from);
}
