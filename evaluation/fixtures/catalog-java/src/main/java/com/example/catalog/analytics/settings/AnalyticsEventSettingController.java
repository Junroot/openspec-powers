package com.example.catalog.analytics.settings;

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
@RequestMapping("/analytics/settings")
public class AnalyticsEventSettingController {

    private final AnalyticsEventSettingService analyticsEventSettingService;
    private final AnalyticsEventSettingCatalogStats analyticsEventSettingCatalogStats;

    public AnalyticsEventSettingController(AnalyticsEventSettingService analyticsEventSettingService, AnalyticsEventSettingCatalogStats analyticsEventSettingCatalogStats) {
        this.analyticsEventSettingService = analyticsEventSettingService;
        this.analyticsEventSettingCatalogStats = analyticsEventSettingCatalogStats;
    }

    @GetMapping
    public List<AnalyticsEventSettingResponse> list() {
        return analyticsEventSettingService.list();
    }

    @GetMapping("/{id}")
    public AnalyticsEventSettingResponse get(@PathVariable long id) {
        return analyticsEventSettingService.get(id);
    }

    @PostMapping
    public AnalyticsEventSettingResponse create(@RequestBody AnalyticsEventSettingRequest request) {
        return analyticsEventSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return analyticsEventSettingService.countsByStatus();
    }

    @GetMapping("/badges/{categoryId}")
    public AnalyticsEventSettingBadge badge(@PathVariable long categoryId) {
        return analyticsEventSettingService.badge(categoryId);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return analyticsEventSettingCatalogStats.countItemsFrom(minPriceCents);
    }
}
