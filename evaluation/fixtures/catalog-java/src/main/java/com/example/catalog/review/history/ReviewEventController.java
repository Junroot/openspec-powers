package com.example.catalog.review.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reviews/history")
public class ReviewEventController {

    private final ReviewEventService reviewEventService;

    public ReviewEventController(ReviewEventService reviewEventService) {
        this.reviewEventService = reviewEventService;
    }

    @GetMapping
    public List<ReviewEventResponse> list() {
        return reviewEventService.list();
    }

    @GetMapping("/{id}")
    public ReviewEventResponse get(@PathVariable long id) {
        return reviewEventService.get(id);
    }

    @PostMapping
    public ReviewEventResponse create(@RequestBody ReviewEventRequest request) {
        return reviewEventService.create(request);
    }

    @GetMapping("/recent")
    public List<ReviewEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return reviewEventService.recent(limit);
    }
}
