package com.example.catalog.analytics.history;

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
@RequestMapping("/analytics/history")
public class AnalyticsEventEventController {

    private final AnalyticsEventEventService analyticsEventEventService;
    private final AnalyticsEventEventMaintenance analyticsEventEventMaintenance;
    private final AnalyticsEventEventCatalogStats analyticsEventEventCatalogStats;

    public AnalyticsEventEventController(AnalyticsEventEventService analyticsEventEventService, AnalyticsEventEventMaintenance analyticsEventEventMaintenance, AnalyticsEventEventCatalogStats analyticsEventEventCatalogStats) {
        this.analyticsEventEventService = analyticsEventEventService;
        this.analyticsEventEventMaintenance = analyticsEventEventMaintenance;
        this.analyticsEventEventCatalogStats = analyticsEventEventCatalogStats;
    }

    @GetMapping
    public List<AnalyticsEventEventResponse> list() {
        return analyticsEventEventService.list();
    }

    @GetMapping("/{id}")
    public AnalyticsEventEventResponse get(@PathVariable long id) {
        return analyticsEventEventService.get(id);
    }

    @PostMapping
    public AnalyticsEventEventResponse create(@RequestBody AnalyticsEventEventRequest request) {
        return analyticsEventEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return analyticsEventEventService.archiveOlderThan(days);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return analyticsEventEventMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return analyticsEventEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
