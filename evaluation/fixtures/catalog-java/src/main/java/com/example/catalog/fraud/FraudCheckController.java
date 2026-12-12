package com.example.catalog.fraud;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fraud")
public class FraudCheckController {

    private final FraudCheckService fraudCheckService;
    private final FraudCheckMaintenance fraudCheckMaintenance;
    private final FraudCheckCatalogStats fraudCheckCatalogStats;

    public FraudCheckController(FraudCheckService fraudCheckService, FraudCheckMaintenance fraudCheckMaintenance, FraudCheckCatalogStats fraudCheckCatalogStats) {
        this.fraudCheckService = fraudCheckService;
        this.fraudCheckMaintenance = fraudCheckMaintenance;
        this.fraudCheckCatalogStats = fraudCheckCatalogStats;
    }

    @GetMapping
    public List<FraudCheckResponse> list() {
        return fraudCheckService.list();
    }

    @GetMapping("/{id}")
    public FraudCheckResponse get(@PathVariable long id) {
        return fraudCheckService.get(id);
    }

    @PostMapping
    public FraudCheckResponse create(@RequestBody FraudCheckRequest request) {
        return fraudCheckService.create(request);
    }

    @GetMapping("/recent")
    public List<FraudCheckResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return fraudCheckService.recent(limit);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return fraudCheckMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return fraudCheckCatalogStats.countItemsFrom(minPriceCents);
    }
}
