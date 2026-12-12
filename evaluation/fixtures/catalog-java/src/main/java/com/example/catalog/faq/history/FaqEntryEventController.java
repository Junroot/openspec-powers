package com.example.catalog.faq.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/faq/history")
public class FaqEntryEventController {

    private final FaqEntryEventService faqEntryEventService;
    private final FaqEntryEventMaintenance faqEntryEventMaintenance;

    public FaqEntryEventController(FaqEntryEventService faqEntryEventService, FaqEntryEventMaintenance faqEntryEventMaintenance) {
        this.faqEntryEventService = faqEntryEventService;
        this.faqEntryEventMaintenance = faqEntryEventMaintenance;
    }

    @GetMapping
    public List<FaqEntryEventResponse> list() {
        return faqEntryEventService.list();
    }

    @GetMapping("/{id}")
    public FaqEntryEventResponse get(@PathVariable long id) {
        return faqEntryEventService.get(id);
    }

    @PostMapping
    public FaqEntryEventResponse create(@RequestBody FaqEntryEventRequest request) {
        return faqEntryEventService.create(request);
    }

    @GetMapping("/recent")
    public List<FaqEntryEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return faqEntryEventService.recent(limit);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return faqEntryEventMaintenance.expireStale(days);
    }
}
