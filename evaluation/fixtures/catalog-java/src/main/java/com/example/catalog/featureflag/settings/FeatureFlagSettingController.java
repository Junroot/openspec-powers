package com.example.catalog.featureflag.settings;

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
@RequestMapping("/feature-flags/settings")
public class FeatureFlagSettingController {

    private final FeatureFlagSettingService featureFlagSettingService;

    public FeatureFlagSettingController(FeatureFlagSettingService featureFlagSettingService) {
        this.featureFlagSettingService = featureFlagSettingService;
    }

    @GetMapping
    public List<FeatureFlagSettingResponse> list() {
        return featureFlagSettingService.list();
    }

    @GetMapping("/{id}")
    public FeatureFlagSettingResponse get(@PathVariable long id) {
        return featureFlagSettingService.get(id);
    }

    @PostMapping
    public FeatureFlagSettingResponse create(@RequestBody FeatureFlagSettingRequest request) {
        return featureFlagSettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return featureFlagSettingService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public FeatureFlagSettingItemView item(@PathVariable long id) {
        return featureFlagSettingService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public FeatureFlagSettingPriceView price(@PathVariable long id) {
        return featureFlagSettingService.priceView(id);
    }
}
