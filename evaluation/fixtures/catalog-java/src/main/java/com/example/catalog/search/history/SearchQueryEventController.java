package com.example.catalog.search.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/search/history")
public class SearchQueryEventController {

    private final SearchQueryEventService searchQueryEventService;

    public SearchQueryEventController(SearchQueryEventService searchQueryEventService) {
        this.searchQueryEventService = searchQueryEventService;
    }

    @GetMapping
    public List<SearchQueryEventResponse> list() {
        return searchQueryEventService.list();
    }

    @GetMapping("/{id}")
    public SearchQueryEventResponse get(@PathVariable long id) {
        return searchQueryEventService.get(id);
    }

    @PostMapping
    public SearchQueryEventResponse create(@RequestBody SearchQueryEventRequest request) {
        return searchQueryEventService.create(request);
    }

    @GetMapping("/recent")
    public List<SearchQueryEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return searchQueryEventService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public SearchQueryEventItemView item(@PathVariable long id) {
        return searchQueryEventService.itemView(id);
    }
}
