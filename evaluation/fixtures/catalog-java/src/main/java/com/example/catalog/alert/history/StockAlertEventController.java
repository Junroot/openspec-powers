package com.example.catalog.alert.history;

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
@RequestMapping("/alerts/history")
public class StockAlertEventController {

    private final StockAlertEventService stockAlertEventService;

    public StockAlertEventController(StockAlertEventService stockAlertEventService) {
        this.stockAlertEventService = stockAlertEventService;
    }

    @GetMapping
    public List<StockAlertEventResponse> list() {
        return stockAlertEventService.list();
    }

    @GetMapping("/{id}")
    public StockAlertEventResponse get(@PathVariable long id) {
        return stockAlertEventService.get(id);
    }

    @PostMapping
    public StockAlertEventResponse create(@RequestBody StockAlertEventRequest request) {
        return stockAlertEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return stockAlertEventService.archiveOlderThan(days);
    }
}
