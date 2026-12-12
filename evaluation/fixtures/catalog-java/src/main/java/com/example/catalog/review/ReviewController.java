package com.example.catalog.review;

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
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<ReviewResponse> list() {
        return reviewService.list();
    }

    @GetMapping("/{id}")
    public ReviewResponse get(@PathVariable long id) {
        return reviewService.get(id);
    }

    @PostMapping
    public ReviewResponse create(@RequestBody ReviewRequest request) {
        return reviewService.create(request);
    }

    @PatchMapping("/{id}/close")
    public ReviewResponse close(@PathVariable long id) {
        return reviewService.close(id);
    }

    @GetMapping("/by-status")
    public List<ReviewResponse> byStatus(@RequestParam String status) {
        return reviewService.byStatus(status);
    }
}
