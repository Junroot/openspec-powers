package com.example.catalog.risk;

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
@RequestMapping("/risk")
public class RiskScoreController {

    private final RiskScoreService riskScoreService;

    public RiskScoreController(RiskScoreService riskScoreService) {
        this.riskScoreService = riskScoreService;
    }

    @GetMapping
    public List<RiskScoreResponse> list() {
        return riskScoreService.list();
    }

    @GetMapping("/{id}")
    public RiskScoreResponse get(@PathVariable long id) {
        return riskScoreService.get(id);
    }

    @PostMapping
    public RiskScoreResponse create(@RequestBody RiskScoreRequest request) {
        return riskScoreService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return riskScoreService.archiveOlderThan(days);
    }
}
