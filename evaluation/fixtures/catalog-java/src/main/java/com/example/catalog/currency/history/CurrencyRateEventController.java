package com.example.catalog.currency.history;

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
@RequestMapping("/currency-rates/history")
public class CurrencyRateEventController {

    private final CurrencyRateEventService currencyRateEventService;

    public CurrencyRateEventController(CurrencyRateEventService currencyRateEventService) {
        this.currencyRateEventService = currencyRateEventService;
    }

    @GetMapping
    public List<CurrencyRateEventResponse> list() {
        return currencyRateEventService.list();
    }

    @GetMapping("/{id}")
    public CurrencyRateEventResponse get(@PathVariable long id) {
        return currencyRateEventService.get(id);
    }

    @PostMapping
    public CurrencyRateEventResponse create(@RequestBody CurrencyRateEventRequest request) {
        return currencyRateEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return currencyRateEventService.archiveOlderThan(days);
    }
}
