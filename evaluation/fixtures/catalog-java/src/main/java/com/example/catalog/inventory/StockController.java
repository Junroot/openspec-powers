package com.example.catalog.inventory;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/{itemId}")
    public StockLevelResponse get(@PathVariable long itemId) {
        return stockService.availability(itemId);
    }

    @PostMapping
    public StockLevelResponse adjust(@RequestBody StockAdjustRequest request) {
        return stockService.adjust(request);
    }
}
