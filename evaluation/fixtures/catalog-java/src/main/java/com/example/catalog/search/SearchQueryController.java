package com.example.catalog.search;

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
@RequestMapping("/search")
public class SearchQueryController {

    private final SearchQueryService searchQueryService;

    public SearchQueryController(SearchQueryService searchQueryService) {
        this.searchQueryService = searchQueryService;
    }

    @GetMapping
    public List<SearchQueryResponse> list() {
        return searchQueryService.list();
    }

    @GetMapping("/{id}")
    public SearchQueryResponse get(@PathVariable long id) {
        return searchQueryService.get(id);
    }

    @PostMapping
    public SearchQueryResponse create(@RequestBody SearchQueryRequest request) {
        return searchQueryService.create(request);
    }

    @PatchMapping("/{id}/close")
    public SearchQueryResponse close(@PathVariable long id) {
        return searchQueryService.close(id);
    }

    @GetMapping("/by-status")
    public List<SearchQueryResponse> byStatus(@RequestParam String status) {
        return searchQueryService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public SearchQueryItemView item(@PathVariable long id) {
        return searchQueryService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public SearchQueryPriceView price(@PathVariable long id) {
        return searchQueryService.priceView(id);
    }
}
