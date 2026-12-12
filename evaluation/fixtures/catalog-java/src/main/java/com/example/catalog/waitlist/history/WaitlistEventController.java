package com.example.catalog.waitlist.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/waitlists/history")
public class WaitlistEventController {

    private final WaitlistEventService waitlistEventService;
    private final WaitlistEventMaintenance waitlistEventMaintenance;
    private final WaitlistEventCatalogStats waitlistEventCatalogStats;

    public WaitlistEventController(WaitlistEventService waitlistEventService, WaitlistEventMaintenance waitlistEventMaintenance, WaitlistEventCatalogStats waitlistEventCatalogStats) {
        this.waitlistEventService = waitlistEventService;
        this.waitlistEventMaintenance = waitlistEventMaintenance;
        this.waitlistEventCatalogStats = waitlistEventCatalogStats;
    }

    @GetMapping
    public List<WaitlistEventResponse> list() {
        return waitlistEventService.list();
    }

    @GetMapping("/{id}")
    public WaitlistEventResponse get(@PathVariable long id) {
        return waitlistEventService.get(id);
    }

    @PostMapping
    public WaitlistEventResponse create(@RequestBody WaitlistEventRequest request) {
        return waitlistEventService.create(request);
    }

    @GetMapping("/recent")
    public List<WaitlistEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return waitlistEventService.recent(limit);
    }

    @GetMapping("/badges/{categoryId}")
    public WaitlistEventBadge badge(@PathVariable long categoryId) {
        return waitlistEventService.badge(categoryId);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return waitlistEventMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return waitlistEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
