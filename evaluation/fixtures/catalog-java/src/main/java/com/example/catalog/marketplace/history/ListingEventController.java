package com.example.catalog.marketplace.history;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/marketplace/history")
public class ListingEventController {

    private final ListingEventService listingEventService;

    public ListingEventController(ListingEventService listingEventService) {
        this.listingEventService = listingEventService;
    }

    @GetMapping
    public List<ListingEventResponse> list() {
        return listingEventService.list();
    }

    @GetMapping("/{id}")
    public ListingEventResponse get(@PathVariable long id) {
        return listingEventService.get(id);
    }

    @PostMapping
    public ListingEventResponse create(@RequestBody ListingEventRequest request) {
        return listingEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return listingEventService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public ListingEventItemView item(@PathVariable long id) {
        return listingEventService.itemView(id);
    }
}
