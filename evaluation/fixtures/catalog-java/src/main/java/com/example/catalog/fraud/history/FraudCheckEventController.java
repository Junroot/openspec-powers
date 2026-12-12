package com.example.catalog.fraud.history;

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
@RequestMapping("/fraud/history")
public class FraudCheckEventController {

    private final FraudCheckEventService fraudCheckEventService;
    private final FraudCheckEventCatalogStats fraudCheckEventCatalogStats;

    public FraudCheckEventController(FraudCheckEventService fraudCheckEventService, FraudCheckEventCatalogStats fraudCheckEventCatalogStats) {
        this.fraudCheckEventService = fraudCheckEventService;
        this.fraudCheckEventCatalogStats = fraudCheckEventCatalogStats;
    }

    @GetMapping
    public List<FraudCheckEventResponse> list() {
        return fraudCheckEventService.list();
    }

    @GetMapping("/{id}")
    public FraudCheckEventResponse get(@PathVariable long id) {
        return fraudCheckEventService.get(id);
    }

    @PostMapping
    public FraudCheckEventResponse create(@RequestBody FraudCheckEventRequest request) {
        return fraudCheckEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public FraudCheckEventResponse close(@PathVariable long id) {
        return fraudCheckEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<FraudCheckEventResponse> byStatus(@RequestParam String status) {
        return fraudCheckEventService.byStatus(status);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return fraudCheckEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
