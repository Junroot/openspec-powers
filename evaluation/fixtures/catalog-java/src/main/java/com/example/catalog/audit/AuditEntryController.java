package com.example.catalog.audit;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit")
public class AuditEntryController {

    private final AuditEntryService auditEntryService;

    public AuditEntryController(AuditEntryService auditEntryService) {
        this.auditEntryService = auditEntryService;
    }

    @GetMapping
    public List<AuditEntryResponse> list() {
        return auditEntryService.list();
    }

    @GetMapping("/{id}")
    public AuditEntryResponse get(@PathVariable long id) {
        return auditEntryService.get(id);
    }

    @PostMapping
    public AuditEntryResponse create(@RequestBody AuditEntryRequest request) {
        return auditEntryService.create(request);
    }

    @GetMapping("/recent")
    public List<AuditEntryResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return auditEntryService.recent(limit);
    }
}
