package com.example.catalog.checkout;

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
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final CheckoutCatalogStats checkoutCatalogStats;

    public CheckoutController(CheckoutService checkoutService, CheckoutCatalogStats checkoutCatalogStats) {
        this.checkoutService = checkoutService;
        this.checkoutCatalogStats = checkoutCatalogStats;
    }

    @GetMapping
    public List<CheckoutResponse> list() {
        return checkoutService.list();
    }

    @GetMapping("/{id}")
    public CheckoutResponse get(@PathVariable long id) {
        return checkoutService.get(id);
    }

    @PostMapping
    public CheckoutResponse create(@RequestBody CheckoutRequest request) {
        return checkoutService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return checkoutService.countsByStatus();
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return checkoutCatalogStats.countItemsFrom(minPriceCents);
    }
}
