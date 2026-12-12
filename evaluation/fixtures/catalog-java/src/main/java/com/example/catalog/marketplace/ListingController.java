package com.example.catalog.marketplace;

import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/marketplace")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping
    public List<ListingResponse> list() {
        return listingService.list();
    }

    @GetMapping("/{id}")
    public ListingResponse get(@PathVariable long id) {
        return listingService.get(id);
    }

    @PostMapping
    public ListingResponse create(@RequestBody ListingRequest request) {
        return listingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return listingService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public ListingItemView item(@PathVariable long id) {
        return listingService.itemView(id);
    }
}
