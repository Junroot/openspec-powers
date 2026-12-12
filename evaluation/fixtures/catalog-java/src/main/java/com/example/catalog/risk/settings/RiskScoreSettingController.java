package com.example.catalog.risk.settings;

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
@RequestMapping("/risk/settings")
public class RiskScoreSettingController {

    private final RiskScoreSettingService riskScoreSettingService;

    public RiskScoreSettingController(RiskScoreSettingService riskScoreSettingService) {
        this.riskScoreSettingService = riskScoreSettingService;
    }

    @GetMapping
    public List<RiskScoreSettingResponse> list() {
        return riskScoreSettingService.list();
    }

    @GetMapping("/{id}")
    public RiskScoreSettingResponse get(@PathVariable long id) {
        return riskScoreSettingService.get(id);
    }

    @PostMapping
    public RiskScoreSettingResponse create(@RequestBody RiskScoreSettingRequest request) {
        return riskScoreSettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return riskScoreSettingService.archiveOlderThan(days);
    }
}
