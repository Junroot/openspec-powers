package com.example.catalog.consent.history;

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
@RequestMapping("/consents/history")
public class ConsentEventController {

    private final ConsentEventService consentEventService;

    public ConsentEventController(ConsentEventService consentEventService) {
        this.consentEventService = consentEventService;
    }

    @GetMapping
    public List<ConsentEventResponse> list() {
        return consentEventService.list();
    }

    @GetMapping("/{id}")
    public ConsentEventResponse get(@PathVariable long id) {
        return consentEventService.get(id);
    }

    @PostMapping
    public ConsentEventResponse create(@RequestBody ConsentEventRequest request) {
        return consentEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return consentEventService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public ConsentEventItemView item(@PathVariable long id) {
        return consentEventService.itemView(id);
    }

    @GetMapping("/badges/{categoryId}")
    public ConsentEventBadge badge(@PathVariable long categoryId) {
        return consentEventService.badge(categoryId);
    }
}
