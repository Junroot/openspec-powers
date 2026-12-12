package com.example.catalog.tax.settings;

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
@RequestMapping("/tax/settings")
public class TaxRateSettingController {

    private final TaxRateSettingService taxRateSettingService;

    public TaxRateSettingController(TaxRateSettingService taxRateSettingService) {
        this.taxRateSettingService = taxRateSettingService;
    }

    @GetMapping
    public List<TaxRateSettingResponse> list() {
        return taxRateSettingService.list();
    }

    @GetMapping("/{id}")
    public TaxRateSettingResponse get(@PathVariable long id) {
        return taxRateSettingService.get(id);
    }

    @PostMapping
    public TaxRateSettingResponse create(@RequestBody TaxRateSettingRequest request) {
        return taxRateSettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return taxRateSettingService.archiveOlderThan(days);
    }
}
