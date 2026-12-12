package com.example.catalog.checkout.history;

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
@RequestMapping("/checkout/history")
public class CheckoutEventController {

    private final CheckoutEventService checkoutEventService;
    private final CheckoutEventCatalogStats checkoutEventCatalogStats;

    public CheckoutEventController(CheckoutEventService checkoutEventService, CheckoutEventCatalogStats checkoutEventCatalogStats) {
        this.checkoutEventService = checkoutEventService;
        this.checkoutEventCatalogStats = checkoutEventCatalogStats;
    }

    @GetMapping
    public List<CheckoutEventResponse> list() {
        return checkoutEventService.list();
    }

    @GetMapping("/{id}")
    public CheckoutEventResponse get(@PathVariable long id) {
        return checkoutEventService.get(id);
    }

    @PostMapping
    public CheckoutEventResponse create(@RequestBody CheckoutEventRequest request) {
        return checkoutEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return checkoutEventService.archiveOlderThan(days);
    }

    @GetMapping("/badges/{categoryId}")
    public CheckoutEventBadge badge(@PathVariable long categoryId) {
        return checkoutEventService.badge(categoryId);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return checkoutEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
