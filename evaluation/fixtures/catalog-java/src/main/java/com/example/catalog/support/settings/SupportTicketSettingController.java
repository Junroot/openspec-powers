package com.example.catalog.support.settings;

import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/support/settings")
public class SupportTicketSettingController {

    private final SupportTicketSettingService supportTicketSettingService;
    private final SupportTicketSettingCatalogStats supportTicketSettingCatalogStats;

    public SupportTicketSettingController(SupportTicketSettingService supportTicketSettingService, SupportTicketSettingCatalogStats supportTicketSettingCatalogStats) {
        this.supportTicketSettingService = supportTicketSettingService;
        this.supportTicketSettingCatalogStats = supportTicketSettingCatalogStats;
    }

    @GetMapping
    public List<SupportTicketSettingResponse> list() {
        return supportTicketSettingService.list();
    }

    @GetMapping("/{id}")
    public SupportTicketSettingResponse get(@PathVariable long id) {
        return supportTicketSettingService.get(id);
    }

    @PostMapping
    public SupportTicketSettingResponse create(@RequestBody SupportTicketSettingRequest request) {
        return supportTicketSettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return supportTicketSettingService.archiveOlderThan(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return supportTicketSettingCatalogStats.countItemsFrom(minPriceCents);
    }
}
