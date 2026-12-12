package com.example.catalog.recommendation.history;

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
@RequestMapping("/recommendations/history")
public class RecommendationEventController {

    private final RecommendationEventService recommendationEventService;
    private final RecommendationEventMaintenance recommendationEventMaintenance;

    public RecommendationEventController(RecommendationEventService recommendationEventService, RecommendationEventMaintenance recommendationEventMaintenance) {
        this.recommendationEventService = recommendationEventService;
        this.recommendationEventMaintenance = recommendationEventMaintenance;
    }

    @GetMapping
    public List<RecommendationEventResponse> list() {
        return recommendationEventService.list();
    }

    @GetMapping("/{id}")
    public RecommendationEventResponse get(@PathVariable long id) {
        return recommendationEventService.get(id);
    }

    @PostMapping
    public RecommendationEventResponse create(@RequestBody RecommendationEventRequest request) {
        return recommendationEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public RecommendationEventResponse close(@PathVariable long id) {
        return recommendationEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<RecommendationEventResponse> byStatus(@RequestParam String status) {
        return recommendationEventService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public RecommendationEventItemView item(@PathVariable long id) {
        return recommendationEventService.itemView(id);
    }

    @GetMapping("/badges/{categoryId}")
    public RecommendationEventBadge badge(@PathVariable long categoryId) {
        return recommendationEventService.badge(categoryId);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return recommendationEventMaintenance.expireStale(days);
    }
}
