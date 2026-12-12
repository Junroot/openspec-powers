package com.example.catalog.loyalty;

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
@RequestMapping("/loyalty")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;
    private final LoyaltyMaintenance loyaltyMaintenance;
    private final LoyaltyCatalogStats loyaltyCatalogStats;

    public LoyaltyController(LoyaltyService loyaltyService, LoyaltyMaintenance loyaltyMaintenance, LoyaltyCatalogStats loyaltyCatalogStats) {
        this.loyaltyService = loyaltyService;
        this.loyaltyMaintenance = loyaltyMaintenance;
        this.loyaltyCatalogStats = loyaltyCatalogStats;
    }

    @GetMapping
    public List<LoyaltyResponse> list() {
        return loyaltyService.list();
    }

    @GetMapping("/{id}")
    public LoyaltyResponse get(@PathVariable long id) {
        return loyaltyService.get(id);
    }

    @PostMapping
    public LoyaltyResponse create(@RequestBody LoyaltyRequest request) {
        return loyaltyService.create(request);
    }

    @PatchMapping("/{id}/close")
    public LoyaltyResponse close(@PathVariable long id) {
        return loyaltyService.close(id);
    }

    @GetMapping("/by-status")
    public List<LoyaltyResponse> byStatus(@RequestParam String status) {
        return loyaltyService.byStatus(status);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return loyaltyMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return loyaltyCatalogStats.countItemsFrom(minPriceCents);
    }
}
