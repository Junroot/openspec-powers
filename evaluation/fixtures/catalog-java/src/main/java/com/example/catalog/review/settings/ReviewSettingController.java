package com.example.catalog.review.settings;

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
@RequestMapping("/reviews/settings")
public class ReviewSettingController {

    private final ReviewSettingService reviewSettingService;
    private final ReviewSettingMaintenance reviewSettingMaintenance;

    public ReviewSettingController(ReviewSettingService reviewSettingService, ReviewSettingMaintenance reviewSettingMaintenance) {
        this.reviewSettingService = reviewSettingService;
        this.reviewSettingMaintenance = reviewSettingMaintenance;
    }

    @GetMapping
    public List<ReviewSettingResponse> list() {
        return reviewSettingService.list();
    }

    @GetMapping("/{id}")
    public ReviewSettingResponse get(@PathVariable long id) {
        return reviewSettingService.get(id);
    }

    @PostMapping
    public ReviewSettingResponse create(@RequestBody ReviewSettingRequest request) {
        return reviewSettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public ReviewSettingResponse close(@PathVariable long id) {
        return reviewSettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<ReviewSettingResponse> byStatus(@RequestParam String status) {
        return reviewSettingService.byStatus(status);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return reviewSettingMaintenance.expireStale(days);
    }
}
