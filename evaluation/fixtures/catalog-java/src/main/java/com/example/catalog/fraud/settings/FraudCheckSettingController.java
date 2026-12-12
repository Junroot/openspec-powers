package com.example.catalog.fraud.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fraud/settings")
public class FraudCheckSettingController {

    private final FraudCheckSettingService fraudCheckSettingService;
    private final FraudCheckSettingCatalogStats fraudCheckSettingCatalogStats;

    public FraudCheckSettingController(FraudCheckSettingService fraudCheckSettingService, FraudCheckSettingCatalogStats fraudCheckSettingCatalogStats) {
        this.fraudCheckSettingService = fraudCheckSettingService;
        this.fraudCheckSettingCatalogStats = fraudCheckSettingCatalogStats;
    }

    @GetMapping
    public List<FraudCheckSettingResponse> list() {
        return fraudCheckSettingService.list();
    }

    @GetMapping("/{id}")
    public FraudCheckSettingResponse get(@PathVariable long id) {
        return fraudCheckSettingService.get(id);
    }

    @PostMapping
    public FraudCheckSettingResponse create(@RequestBody FraudCheckSettingRequest request) {
        return fraudCheckSettingService.create(request);
    }

    @GetMapping("/recent")
    public List<FraudCheckSettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return fraudCheckSettingService.recent(limit);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return fraudCheckSettingCatalogStats.countItemsFrom(minPriceCents);
    }
}
