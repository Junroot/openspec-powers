package com.example.catalog.order;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderSummaryController {

    private final OrderSummaryService summaryService;

    public OrderSummaryController(OrderSummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping("/orders/summary")
    public OrderSummary summary() {
        return summaryService.summarize();
    }
}
