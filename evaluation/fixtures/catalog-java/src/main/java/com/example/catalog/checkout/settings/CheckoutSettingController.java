package com.example.catalog.checkout.settings;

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
@RequestMapping("/checkout/settings")
public class CheckoutSettingController {

    private final CheckoutSettingService checkoutSettingService;
    private final CheckoutSettingMaintenance checkoutSettingMaintenance;
    private final CheckoutSettingCatalogStats checkoutSettingCatalogStats;

    public CheckoutSettingController(CheckoutSettingService checkoutSettingService, CheckoutSettingMaintenance checkoutSettingMaintenance, CheckoutSettingCatalogStats checkoutSettingCatalogStats) {
        this.checkoutSettingService = checkoutSettingService;
        this.checkoutSettingMaintenance = checkoutSettingMaintenance;
        this.checkoutSettingCatalogStats = checkoutSettingCatalogStats;
    }

    @GetMapping
    public List<CheckoutSettingResponse> list() {
        return checkoutSettingService.list();
    }

    @GetMapping("/{id}")
    public CheckoutSettingResponse get(@PathVariable long id) {
        return checkoutSettingService.get(id);
    }

    @PostMapping
    public CheckoutSettingResponse create(@RequestBody CheckoutSettingRequest request) {
        return checkoutSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return checkoutSettingService.countsByStatus();
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return checkoutSettingMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return checkoutSettingCatalogStats.countItemsFrom(minPriceCents);
    }
}
