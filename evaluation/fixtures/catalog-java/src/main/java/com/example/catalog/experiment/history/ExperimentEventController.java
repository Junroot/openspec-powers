package com.example.catalog.experiment.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/experiments/history")
public class ExperimentEventController {

    private final ExperimentEventService experimentEventService;

    public ExperimentEventController(ExperimentEventService experimentEventService) {
        this.experimentEventService = experimentEventService;
    }

    @GetMapping
    public List<ExperimentEventResponse> list() {
        return experimentEventService.list();
    }

    @GetMapping("/{id}")
    public ExperimentEventResponse get(@PathVariable long id) {
        return experimentEventService.get(id);
    }

    @PostMapping
    public ExperimentEventResponse create(@RequestBody ExperimentEventRequest request) {
        return experimentEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public ExperimentEventResponse close(@PathVariable long id) {
        return experimentEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<ExperimentEventResponse> byStatus(@RequestParam String status) {
        return experimentEventService.byStatus(status);
    }

    @GetMapping("/badges/{categoryId}")
    public ExperimentEventBadge badge(@PathVariable long categoryId) {
        return experimentEventService.badge(categoryId);
    }
}
