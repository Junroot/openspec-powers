package com.example.catalog.currency.settings;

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
@RequestMapping("/currency-rates/settings")
public class CurrencyRateSettingController {

    private final CurrencyRateSettingService currencyRateSettingService;
    private final CurrencyRateSettingMaintenance currencyRateSettingMaintenance;

    public CurrencyRateSettingController(CurrencyRateSettingService currencyRateSettingService, CurrencyRateSettingMaintenance currencyRateSettingMaintenance) {
        this.currencyRateSettingService = currencyRateSettingService;
        this.currencyRateSettingMaintenance = currencyRateSettingMaintenance;
    }

    @GetMapping
    public List<CurrencyRateSettingResponse> list() {
        return currencyRateSettingService.list();
    }

    @GetMapping("/{id}")
    public CurrencyRateSettingResponse get(@PathVariable long id) {
        return currencyRateSettingService.get(id);
    }

    @PostMapping
    public CurrencyRateSettingResponse create(@RequestBody CurrencyRateSettingRequest request) {
        return currencyRateSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return currencyRateSettingService.countsByStatus();
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return currencyRateSettingMaintenance.expireStale(days);
    }
}
