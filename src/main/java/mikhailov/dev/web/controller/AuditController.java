package mikhailov.dev.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.domain.enums.AuditEventType;
import mikhailov.dev.service.AuditService;
import mikhailov.dev.web.dto.response.AuditEventResponse;
import mikhailov.dev.web.mapper.AuditWebMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/audit-events")
@RequiredArgsConstructor
public class AuditController {
    private final AuditService auditService;
    private final AuditWebMapper auditWebMapper;

    @GetMapping(params = "!eventType")
    public Page<AuditEventResponse> getAllEvents(@PageableDefault(size = 20) Pageable pageable) {
        log.debug("GET /api/v1/audit-events page={} size={}", pageable.getPageNumber(), pageable.getPageSize());
        return auditWebMapper.toResponsePage(auditService.findAll(pageable));
    }

    @GetMapping(params = "eventType")
    public List<AuditEventResponse> getEventsByType(@RequestParam AuditEventType eventType) {
        log.debug("GET /api/v1/audit-events eventType={}", eventType);
        return auditWebMapper.toResponseList(auditService.findByEventType(eventType));
    }

    @GetMapping("/account/{accountNumber}")
    public List<AuditEventResponse> getEventsByAccountNumber(@PathVariable String accountNumber) {
        log.debug("GET /api/v1/audit-events/account/{}", accountNumber);
        return auditWebMapper.toResponseList(auditService.findByAccountNumber(accountNumber));
    }

    @GetMapping("/failed")
    public List<AuditEventResponse> getFailedEvents() {
        log.debug("GET /api/v1/audit-events/failed");
        return auditWebMapper.toResponseList(auditService.findFailedEvents());
    }
}