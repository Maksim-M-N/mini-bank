package mikhailov.dev.web.controller;

import lombok.RequiredArgsConstructor;
import mikhailov.dev.domain.enums.AuditEventType;
import mikhailov.dev.service.AuditService;
import mikhailov.dev.web.dto.response.AuditEventResponse;
import mikhailov.dev.web.mapper.AuditWebMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit-events")
@RequiredArgsConstructor
public class AuditController {
    private final AuditService auditService;
    private final AuditWebMapper auditWebMapper;

    @GetMapping(params = "!eventType")
    public Page<AuditEventResponse> getAllEvents(@PageableDefault(size = 20) Pageable pageable) {
        return auditWebMapper.toResponsePage(auditService.findAll(pageable));
    }

    @GetMapping(params = "eventType")
    public List<AuditEventResponse> getEventsByType(@RequestParam AuditEventType eventType) {
        return auditWebMapper.toResponseList(auditService.findByEventType(eventType));
    }

    @GetMapping("/account/{accountNumber}")
    public List<AuditEventResponse> getEventsByAccountNumber(@PathVariable String accountNumber) {
        return auditWebMapper.toResponseList(auditService.findByAccountNumber(accountNumber));
    }

    @GetMapping("/failed")
    public List<AuditEventResponse> getFailedEvents() {
        return auditWebMapper.toResponseList(auditService.findFailedEvents());
    }
}