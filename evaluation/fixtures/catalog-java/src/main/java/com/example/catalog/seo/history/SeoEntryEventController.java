package com.example.catalog.seo.history;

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
@RequestMapping("/seo/history")
public class SeoEntryEventController {

    private final SeoEntryEventService seoEntryEventService;
    private final SeoEntryEventMaintenance seoEntryEventMaintenance;

    public SeoEntryEventController(SeoEntryEventService seoEntryEventService, SeoEntryEventMaintenance seoEntryEventMaintenance) {
        this.seoEntryEventService = seoEntryEventService;
        this.seoEntryEventMaintenance = seoEntryEventMaintenance;
    }

    @GetMapping
    public List<SeoEntryEventResponse> list() {
        return seoEntryEventService.list();
    }

    @GetMapping("/{id}")
    public SeoEntryEventResponse get(@PathVariable long id) {
        return seoEntryEventService.get(id);
    }

    @PostMapping
    public SeoEntryEventResponse create(@RequestBody SeoEntryEventRequest request) {
        return seoEntryEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return seoEntryEventService.countsByStatus();
    }

    @GetMapping("/badges/{categoryId}")
    public SeoEntryEventBadge badge(@PathVariable long categoryId) {
        return seoEntryEventService.badge(categoryId);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return seoEntryEventMaintenance.expireStale(days);
    }
}
