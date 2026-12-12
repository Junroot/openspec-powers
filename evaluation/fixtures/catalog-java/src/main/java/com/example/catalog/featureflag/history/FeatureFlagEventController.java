package com.example.catalog.featureflag.history;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feature-flags/history")
public class FeatureFlagEventController {

    private final FeatureFlagEventService featureFlagEventService;

    public FeatureFlagEventController(FeatureFlagEventService featureFlagEventService) {
        this.featureFlagEventService = featureFlagEventService;
    }

    @GetMapping
    public List<FeatureFlagEventResponse> list() {
        return featureFlagEventService.list();
    }

    @GetMapping("/{id}")
    public FeatureFlagEventResponse get(@PathVariable long id) {
        return featureFlagEventService.get(id);
    }

    @PostMapping
    public FeatureFlagEventResponse create(@RequestBody FeatureFlagEventRequest request) {
        return featureFlagEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return featureFlagEventService.countsByStatus();
    }
}
