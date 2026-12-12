package com.example.catalog.recommendation.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recommendations/settings")
public class RecommendationSettingController {

    private final RecommendationSettingService recommendationSettingService;

    public RecommendationSettingController(RecommendationSettingService recommendationSettingService) {
        this.recommendationSettingService = recommendationSettingService;
    }

    @GetMapping
    public List<RecommendationSettingResponse> list() {
        return recommendationSettingService.list();
    }

    @GetMapping("/{id}")
    public RecommendationSettingResponse get(@PathVariable long id) {
        return recommendationSettingService.get(id);
    }

    @PostMapping
    public RecommendationSettingResponse create(@RequestBody RecommendationSettingRequest request) {
        return recommendationSettingService.create(request);
    }

    @GetMapping("/recent")
    public List<RecommendationSettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return recommendationSettingService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public RecommendationSettingItemView item(@PathVariable long id) {
        return recommendationSettingService.itemView(id);
    }
}
