package com.example.catalog.subscription.settings;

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
@RequestMapping("/subscriptions/settings")
public class SubscriptionSettingController {

    private final SubscriptionSettingService subscriptionSettingService;

    public SubscriptionSettingController(SubscriptionSettingService subscriptionSettingService) {
        this.subscriptionSettingService = subscriptionSettingService;
    }

    @GetMapping
    public List<SubscriptionSettingResponse> list() {
        return subscriptionSettingService.list();
    }

    @GetMapping("/{id}")
    public SubscriptionSettingResponse get(@PathVariable long id) {
        return subscriptionSettingService.get(id);
    }

    @PostMapping
    public SubscriptionSettingResponse create(@RequestBody SubscriptionSettingRequest request) {
        return subscriptionSettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public SubscriptionSettingResponse close(@PathVariable long id) {
        return subscriptionSettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<SubscriptionSettingResponse> byStatus(@RequestParam String status) {
        return subscriptionSettingService.byStatus(status);
    }
}
