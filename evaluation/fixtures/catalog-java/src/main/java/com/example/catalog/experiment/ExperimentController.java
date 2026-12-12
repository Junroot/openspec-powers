package com.example.catalog.experiment;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/experiments")
public class ExperimentController {

    private final ExperimentService experimentService;

    public ExperimentController(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    @GetMapping
    public List<ExperimentResponse> list() {
        return experimentService.list();
    }

    @GetMapping("/{id}")
    public ExperimentResponse get(@PathVariable long id) {
        return experimentService.get(id);
    }

    @PostMapping
    public ExperimentResponse create(@RequestBody ExperimentRequest request) {
        return experimentService.create(request);
    }

    @GetMapping("/recent")
    public List<ExperimentResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return experimentService.recent(limit);
    }
}
