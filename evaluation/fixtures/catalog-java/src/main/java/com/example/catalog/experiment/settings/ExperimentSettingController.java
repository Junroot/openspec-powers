package com.example.catalog.experiment.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/experiments/settings")
public class ExperimentSettingController {

    private final ExperimentSettingService experimentSettingService;
    private final ExperimentSettingMaintenance experimentSettingMaintenance;

    public ExperimentSettingController(ExperimentSettingService experimentSettingService, ExperimentSettingMaintenance experimentSettingMaintenance) {
        this.experimentSettingService = experimentSettingService;
        this.experimentSettingMaintenance = experimentSettingMaintenance;
    }

    @GetMapping
    public List<ExperimentSettingResponse> list() {
        return experimentSettingService.list();
    }

    @GetMapping("/{id}")
    public ExperimentSettingResponse get(@PathVariable long id) {
        return experimentSettingService.get(id);
    }

    @PostMapping
    public ExperimentSettingResponse create(@RequestBody ExperimentSettingRequest request) {
        return experimentSettingService.create(request);
    }

    @GetMapping("/recent")
    public List<ExperimentSettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return experimentSettingService.recent(limit);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return experimentSettingMaintenance.expireStale(days);
    }
}
