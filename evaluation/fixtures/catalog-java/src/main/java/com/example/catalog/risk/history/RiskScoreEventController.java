package com.example.catalog.risk.history;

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
@RequestMapping("/risk/history")
public class RiskScoreEventController {

    private final RiskScoreEventService riskScoreEventService;
    private final RiskScoreEventMaintenance riskScoreEventMaintenance;

    public RiskScoreEventController(RiskScoreEventService riskScoreEventService, RiskScoreEventMaintenance riskScoreEventMaintenance) {
        this.riskScoreEventService = riskScoreEventService;
        this.riskScoreEventMaintenance = riskScoreEventMaintenance;
    }

    @GetMapping
    public List<RiskScoreEventResponse> list() {
        return riskScoreEventService.list();
    }

    @GetMapping("/{id}")
    public RiskScoreEventResponse get(@PathVariable long id) {
        return riskScoreEventService.get(id);
    }

    @PostMapping
    public RiskScoreEventResponse create(@RequestBody RiskScoreEventRequest request) {
        return riskScoreEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return riskScoreEventService.countsByStatus();
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return riskScoreEventMaintenance.expireStale(days);
    }
}
