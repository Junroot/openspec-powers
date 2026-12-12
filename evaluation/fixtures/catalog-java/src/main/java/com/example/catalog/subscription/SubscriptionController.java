package com.example.catalog.subscription;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final SubscriptionMaintenance subscriptionMaintenance;

    public SubscriptionController(SubscriptionService subscriptionService, SubscriptionMaintenance subscriptionMaintenance) {
        this.subscriptionService = subscriptionService;
        this.subscriptionMaintenance = subscriptionMaintenance;
    }

    @GetMapping
    public List<SubscriptionResponse> list() {
        return subscriptionService.list();
    }

    @GetMapping("/{id}")
    public SubscriptionResponse get(@PathVariable long id) {
        return subscriptionService.get(id);
    }

    @PostMapping
    public SubscriptionResponse create(@RequestBody SubscriptionRequest request) {
        return subscriptionService.create(request);
    }

    @PatchMapping("/{id}/close")
    public SubscriptionResponse close(@PathVariable long id) {
        return subscriptionService.close(id);
    }

    @GetMapping("/by-status")
    public List<SubscriptionResponse> byStatus(@RequestParam String status) {
        return subscriptionService.byStatus(status);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return subscriptionMaintenance.expireStale(days);
    }
}
