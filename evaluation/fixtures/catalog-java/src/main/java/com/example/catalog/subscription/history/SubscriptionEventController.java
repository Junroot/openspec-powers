package com.example.catalog.subscription.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subscriptions/history")
public class SubscriptionEventController {

    private final SubscriptionEventService subscriptionEventService;

    public SubscriptionEventController(SubscriptionEventService subscriptionEventService) {
        this.subscriptionEventService = subscriptionEventService;
    }

    @GetMapping
    public List<SubscriptionEventResponse> list() {
        return subscriptionEventService.list();
    }

    @GetMapping("/{id}")
    public SubscriptionEventResponse get(@PathVariable long id) {
        return subscriptionEventService.get(id);
    }

    @PostMapping
    public SubscriptionEventResponse create(@RequestBody SubscriptionEventRequest request) {
        return subscriptionEventService.create(request);
    }

    @GetMapping("/recent")
    public List<SubscriptionEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return subscriptionEventService.recent(limit);
    }

    @GetMapping("/badges/{categoryId}")
    public SubscriptionEventBadge badge(@PathVariable long categoryId) {
        return subscriptionEventService.badge(categoryId);
    }
}
