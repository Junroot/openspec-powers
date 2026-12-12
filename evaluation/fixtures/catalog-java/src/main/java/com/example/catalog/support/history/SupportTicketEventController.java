package com.example.catalog.support.history;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/support/history")
public class SupportTicketEventController {

    private final SupportTicketEventService supportTicketEventService;
    private final SupportTicketEventCatalogStats supportTicketEventCatalogStats;

    public SupportTicketEventController(SupportTicketEventService supportTicketEventService, SupportTicketEventCatalogStats supportTicketEventCatalogStats) {
        this.supportTicketEventService = supportTicketEventService;
        this.supportTicketEventCatalogStats = supportTicketEventCatalogStats;
    }

    @GetMapping
    public List<SupportTicketEventResponse> list() {
        return supportTicketEventService.list();
    }

    @GetMapping("/{id}")
    public SupportTicketEventResponse get(@PathVariable long id) {
        return supportTicketEventService.get(id);
    }

    @PostMapping
    public SupportTicketEventResponse create(@RequestBody SupportTicketEventRequest request) {
        return supportTicketEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return supportTicketEventService.countsByStatus();
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return supportTicketEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
