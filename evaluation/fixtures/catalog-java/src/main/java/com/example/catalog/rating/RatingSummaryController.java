package com.example.catalog.rating;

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
@RequestMapping("/ratings")
public class RatingSummaryController {

    private final RatingSummaryService ratingSummaryService;

    public RatingSummaryController(RatingSummaryService ratingSummaryService) {
        this.ratingSummaryService = ratingSummaryService;
    }

    @GetMapping
    public List<RatingSummaryResponse> list() {
        return ratingSummaryService.list();
    }

    @GetMapping("/{id}")
    public RatingSummaryResponse get(@PathVariable long id) {
        return ratingSummaryService.get(id);
    }

    @PostMapping
    public RatingSummaryResponse create(@RequestBody RatingSummaryRequest request) {
        return ratingSummaryService.create(request);
    }

    @PatchMapping("/{id}/close")
    public RatingSummaryResponse close(@PathVariable long id) {
        return ratingSummaryService.close(id);
    }

    @GetMapping("/by-status")
    public List<RatingSummaryResponse> byStatus(@RequestParam String status) {
        return ratingSummaryService.byStatus(status);
    }
}
