package com.example.catalog.analytics;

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
@RequestMapping("/analytics")
public class AnalyticsEventController {

    private final AnalyticsEventService analyticsEventService;
    private final AnalyticsEventCatalogStats analyticsEventCatalogStats;

    public AnalyticsEventController(AnalyticsEventService analyticsEventService, AnalyticsEventCatalogStats analyticsEventCatalogStats) {
        this.analyticsEventService = analyticsEventService;
        this.analyticsEventCatalogStats = analyticsEventCatalogStats;
    }

    @GetMapping
    public List<AnalyticsEventResponse> list() {
        return analyticsEventService.list();
    }

    @GetMapping("/{id}")
    public AnalyticsEventResponse get(@PathVariable long id) {
        return analyticsEventService.get(id);
    }

    @PostMapping
    public AnalyticsEventResponse create(@RequestBody AnalyticsEventRequest request) {
        return analyticsEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return analyticsEventService.countsByStatus();
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return analyticsEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
