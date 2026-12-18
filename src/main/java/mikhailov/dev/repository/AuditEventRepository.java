package mikhailov.dev.repository;

import mikhailov.dev.domain.AuditEvent;
import mikhailov.dev.domain.enums.AuditEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
    List<AuditEvent> findByAccountNumberOrderByCreatedAtDesc(String accountNumber);
    List<AuditEvent> findByEventTypeOrderByCreatedAtDesc(AuditEventType auditEventType);
    List<AuditEvent> findBySuccessFalseOrderByCreatedAtDesc();
    Page<AuditEvent> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);
}
