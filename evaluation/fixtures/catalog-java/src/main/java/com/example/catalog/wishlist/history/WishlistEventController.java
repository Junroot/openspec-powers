package com.example.catalog.wishlist.history;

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
@RequestMapping("/wishlists/history")
public class WishlistEventController {

    private final WishlistEventService wishlistEventService;

    public WishlistEventController(WishlistEventService wishlistEventService) {
        this.wishlistEventService = wishlistEventService;
    }

    @GetMapping
    public List<WishlistEventResponse> list() {
        return wishlistEventService.list();
    }

    @GetMapping("/{id}")
    public WishlistEventResponse get(@PathVariable long id) {
        return wishlistEventService.get(id);
    }

    @PostMapping
    public WishlistEventResponse create(@RequestBody WishlistEventRequest request) {
        return wishlistEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return wishlistEventService.archiveOlderThan(days);
    }
}
