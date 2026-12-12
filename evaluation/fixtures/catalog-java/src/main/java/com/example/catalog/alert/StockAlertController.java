package com.example.catalog.alert;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alerts")
public class StockAlertController {

    private final StockAlertService stockAlertService;

    public StockAlertController(StockAlertService stockAlertService) {
        this.stockAlertService = stockAlertService;
    }

    @GetMapping
    public List<StockAlertResponse> list() {
        return stockAlertService.list();
    }

    @GetMapping("/{id}")
    public StockAlertResponse get(@PathVariable long id) {
        return stockAlertService.get(id);
    }

    @PostMapping
    public StockAlertResponse create(@RequestBody StockAlertRequest request) {
        return stockAlertService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return stockAlertService.countsByStatus();
    }

    @GetMapping("/badges/{categoryId}")
    public StockAlertBadge badge(@PathVariable long categoryId) {
        return stockAlertService.badge(categoryId);
    }
}
