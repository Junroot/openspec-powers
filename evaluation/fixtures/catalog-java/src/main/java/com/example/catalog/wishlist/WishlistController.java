package com.example.catalog.wishlist;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wishlists")
public class WishlistController {

    private final WishlistService wishlistService;
    private final WishlistMaintenance wishlistMaintenance;

    public WishlistController(WishlistService wishlistService, WishlistMaintenance wishlistMaintenance) {
        this.wishlistService = wishlistService;
        this.wishlistMaintenance = wishlistMaintenance;
    }

    @GetMapping
    public List<WishlistResponse> list() {
        return wishlistService.list();
    }

    @GetMapping("/{id}")
    public WishlistResponse get(@PathVariable long id) {
        return wishlistService.get(id);
    }

    @PostMapping
    public WishlistResponse create(@RequestBody WishlistRequest request) {
        return wishlistService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return wishlistService.countsByStatus();
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return wishlistMaintenance.expireStale(days);
    }
}
