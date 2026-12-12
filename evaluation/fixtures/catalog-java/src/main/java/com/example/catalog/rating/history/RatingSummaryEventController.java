package com.example.catalog.rating.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ratings/history")
public class RatingSummaryEventController {

    private final RatingSummaryEventService ratingSummaryEventService;

    public RatingSummaryEventController(RatingSummaryEventService ratingSummaryEventService) {
        this.ratingSummaryEventService = ratingSummaryEventService;
    }

    @GetMapping
    public List<RatingSummaryEventResponse> list() {
        return ratingSummaryEventService.list();
    }

    @GetMapping("/{id}")
    public RatingSummaryEventResponse get(@PathVariable long id) {
        return ratingSummaryEventService.get(id);
    }

    @PostMapping
    public RatingSummaryEventResponse create(@RequestBody RatingSummaryEventRequest request) {
        return ratingSummaryEventService.create(request);
    }

    @GetMapping("/recent")
    public List<RatingSummaryEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return ratingSummaryEventService.recent(limit);
    }
}
