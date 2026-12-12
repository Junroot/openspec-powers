package com.example.catalog.compare.history;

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
@RequestMapping("/comparisons/history")
public class ComparisonEventController {

    private final ComparisonEventService comparisonEventService;

    public ComparisonEventController(ComparisonEventService comparisonEventService) {
        this.comparisonEventService = comparisonEventService;
    }

    @GetMapping
    public List<ComparisonEventResponse> list() {
        return comparisonEventService.list();
    }

    @GetMapping("/{id}")
    public ComparisonEventResponse get(@PathVariable long id) {
        return comparisonEventService.get(id);
    }

    @PostMapping
    public ComparisonEventResponse create(@RequestBody ComparisonEventRequest request) {
        return comparisonEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public ComparisonEventResponse close(@PathVariable long id) {
        return comparisonEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<ComparisonEventResponse> byStatus(@RequestParam String status) {
        return comparisonEventService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public ComparisonEventItemView item(@PathVariable long id) {
        return comparisonEventService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public ComparisonEventPriceView price(@PathVariable long id) {
        return comparisonEventService.priceView(id);
    }
}
