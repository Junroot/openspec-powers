package com.example.catalog.featureflag;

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
@RequestMapping("/feature-flags")
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;
    private final FeatureFlagMaintenance featureFlagMaintenance;

    public FeatureFlagController(FeatureFlagService featureFlagService, FeatureFlagMaintenance featureFlagMaintenance) {
        this.featureFlagService = featureFlagService;
        this.featureFlagMaintenance = featureFlagMaintenance;
    }

    @GetMapping
    public List<FeatureFlagResponse> list() {
        return featureFlagService.list();
    }

    @GetMapping("/{id}")
    public FeatureFlagResponse get(@PathVariable long id) {
        return featureFlagService.get(id);
    }

    @PostMapping
    public FeatureFlagResponse create(@RequestBody FeatureFlagRequest request) {
        return featureFlagService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return featureFlagService.archiveOlderThan(days);
    }

    @GetMapping("/badges/{categoryId}")
    public FeatureFlagBadge badge(@PathVariable long categoryId) {
        return featureFlagService.badge(categoryId);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return featureFlagMaintenance.expireStale(days);
    }
}
