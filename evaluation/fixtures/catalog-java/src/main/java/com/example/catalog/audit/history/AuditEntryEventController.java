package com.example.catalog.audit.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit/history")
public class AuditEntryEventController {

    private final AuditEntryEventService auditEntryEventService;

    public AuditEntryEventController(AuditEntryEventService auditEntryEventService) {
        this.auditEntryEventService = auditEntryEventService;
    }

    @GetMapping
    public List<AuditEntryEventResponse> list() {
        return auditEntryEventService.list();
    }

    @GetMapping("/{id}")
    public AuditEntryEventResponse get(@PathVariable long id) {
        return auditEntryEventService.get(id);
    }

    @PostMapping
    public AuditEntryEventResponse create(@RequestBody AuditEntryEventRequest request) {
        return auditEntryEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public AuditEntryEventResponse close(@PathVariable long id) {
        return auditEntryEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<AuditEntryEventResponse> byStatus(@RequestParam String status) {
        return auditEntryEventService.byStatus(status);
    }
}
