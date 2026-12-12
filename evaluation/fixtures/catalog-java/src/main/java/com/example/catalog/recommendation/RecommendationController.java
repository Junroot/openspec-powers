package com.example.catalog.recommendation;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public List<RecommendationResponse> list() {
        return recommendationService.list();
    }

    @GetMapping("/{id}")
    public RecommendationResponse get(@PathVariable long id) {
        return recommendationService.get(id);
    }

    @PostMapping
    public RecommendationResponse create(@RequestBody RecommendationRequest request) {
        return recommendationService.create(request);
    }

    @GetMapping("/recent")
    public List<RecommendationResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return recommendationService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public RecommendationItemView item(@PathVariable long id) {
        return recommendationService.itemView(id);
    }
}
