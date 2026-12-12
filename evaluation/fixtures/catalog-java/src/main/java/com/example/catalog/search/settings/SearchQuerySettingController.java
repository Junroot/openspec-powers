package com.example.catalog.search.settings;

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
@RequestMapping("/search/settings")
public class SearchQuerySettingController {

    private final SearchQuerySettingService searchQuerySettingService;
    private final SearchQuerySettingMaintenance searchQuerySettingMaintenance;

    public SearchQuerySettingController(SearchQuerySettingService searchQuerySettingService, SearchQuerySettingMaintenance searchQuerySettingMaintenance) {
        this.searchQuerySettingService = searchQuerySettingService;
        this.searchQuerySettingMaintenance = searchQuerySettingMaintenance;
    }

    @GetMapping
    public List<SearchQuerySettingResponse> list() {
        return searchQuerySettingService.list();
    }

    @GetMapping("/{id}")
    public SearchQuerySettingResponse get(@PathVariable long id) {
        return searchQuerySettingService.get(id);
    }

    @PostMapping
    public SearchQuerySettingResponse create(@RequestBody SearchQuerySettingRequest request) {
        return searchQuerySettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public SearchQuerySettingResponse close(@PathVariable long id) {
        return searchQuerySettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<SearchQuerySettingResponse> byStatus(@RequestParam String status) {
        return searchQuerySettingService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public SearchQuerySettingItemView item(@PathVariable long id) {
        return searchQuerySettingService.itemView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return searchQuerySettingMaintenance.expireStale(days);
    }
}
