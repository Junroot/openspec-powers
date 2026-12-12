package com.example.catalog.tax;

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
@RequestMapping("/tax")
public class TaxRateController {

    private final TaxRateService taxRateService;

    public TaxRateController(TaxRateService taxRateService) {
        this.taxRateService = taxRateService;
    }

    @GetMapping
    public List<TaxRateResponse> list() {
        return taxRateService.list();
    }

    @GetMapping("/{id}")
    public TaxRateResponse get(@PathVariable long id) {
        return taxRateService.get(id);
    }

    @PostMapping
    public TaxRateResponse create(@RequestBody TaxRateRequest request) {
        return taxRateService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return taxRateService.archiveOlderThan(days);
    }
}
