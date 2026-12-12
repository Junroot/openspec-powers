package com.example.catalog.loyalty.settings;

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
@RequestMapping("/loyalty/settings")
public class LoyaltySettingController {

    private final LoyaltySettingService loyaltySettingService;
    private final LoyaltySettingCatalogStats loyaltySettingCatalogStats;

    public LoyaltySettingController(LoyaltySettingService loyaltySettingService, LoyaltySettingCatalogStats loyaltySettingCatalogStats) {
        this.loyaltySettingService = loyaltySettingService;
        this.loyaltySettingCatalogStats = loyaltySettingCatalogStats;
    }

    @GetMapping
    public List<LoyaltySettingResponse> list() {
        return loyaltySettingService.list();
    }

    @GetMapping("/{id}")
    public LoyaltySettingResponse get(@PathVariable long id) {
        return loyaltySettingService.get(id);
    }

    @PostMapping
    public LoyaltySettingResponse create(@RequestBody LoyaltySettingRequest request) {
        return loyaltySettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public LoyaltySettingResponse close(@PathVariable long id) {
        return loyaltySettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<LoyaltySettingResponse> byStatus(@RequestParam String status) {
        return loyaltySettingService.byStatus(status);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return loyaltySettingCatalogStats.countItemsFrom(minPriceCents);
    }
}
