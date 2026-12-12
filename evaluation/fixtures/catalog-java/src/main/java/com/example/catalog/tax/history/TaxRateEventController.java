package com.example.catalog.tax.history;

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
@RequestMapping("/tax/history")
public class TaxRateEventController {

    private final TaxRateEventService taxRateEventService;
    private final TaxRateEventMaintenance taxRateEventMaintenance;

    public TaxRateEventController(TaxRateEventService taxRateEventService, TaxRateEventMaintenance taxRateEventMaintenance) {
        this.taxRateEventService = taxRateEventService;
        this.taxRateEventMaintenance = taxRateEventMaintenance;
    }

    @GetMapping
    public List<TaxRateEventResponse> list() {
        return taxRateEventService.list();
    }

    @GetMapping("/{id}")
    public TaxRateEventResponse get(@PathVariable long id) {
        return taxRateEventService.get(id);
    }

    @PostMapping
    public TaxRateEventResponse create(@RequestBody TaxRateEventRequest request) {
        return taxRateEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return taxRateEventService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public TaxRateEventItemView item(@PathVariable long id) {
        return taxRateEventService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public TaxRateEventPriceView price(@PathVariable long id) {
        return taxRateEventService.priceView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return taxRateEventMaintenance.expireStale(days);
    }
}
