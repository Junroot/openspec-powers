package com.example.catalog.audit.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit/settings")
public class AuditEntrySettingController {

    private final AuditEntrySettingService auditEntrySettingService;
    private final AuditEntrySettingMaintenance auditEntrySettingMaintenance;

    public AuditEntrySettingController(AuditEntrySettingService auditEntrySettingService, AuditEntrySettingMaintenance auditEntrySettingMaintenance) {
        this.auditEntrySettingService = auditEntrySettingService;
        this.auditEntrySettingMaintenance = auditEntrySettingMaintenance;
    }

    @GetMapping
    public List<AuditEntrySettingResponse> list() {
        return auditEntrySettingService.list();
    }

    @GetMapping("/{id}")
    public AuditEntrySettingResponse get(@PathVariable long id) {
        return auditEntrySettingService.get(id);
    }

    @PostMapping
    public AuditEntrySettingResponse create(@RequestBody AuditEntrySettingRequest request) {
        return auditEntrySettingService.create(request);
    }

    @GetMapping("/recent")
    public List<AuditEntrySettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return auditEntrySettingService.recent(limit);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return auditEntrySettingMaintenance.expireStale(days);
    }
}
