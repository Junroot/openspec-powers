package com.example.catalog.currency;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/currency-rates")
public class CurrencyRateController {

    private final CurrencyRateService currencyRateService;

    public CurrencyRateController(CurrencyRateService currencyRateService) {
        this.currencyRateService = currencyRateService;
    }

    @GetMapping
    public List<CurrencyRateResponse> list() {
        return currencyRateService.list();
    }

    @GetMapping("/{id}")
    public CurrencyRateResponse get(@PathVariable long id) {
        return currencyRateService.get(id);
    }

    @PostMapping
    public CurrencyRateResponse create(@RequestBody CurrencyRateRequest request) {
        return currencyRateService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return currencyRateService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public CurrencyRateItemView item(@PathVariable long id) {
        return currencyRateService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public CurrencyRatePriceView price(@PathVariable long id) {
        return currencyRateService.priceView(id);
    }
}
