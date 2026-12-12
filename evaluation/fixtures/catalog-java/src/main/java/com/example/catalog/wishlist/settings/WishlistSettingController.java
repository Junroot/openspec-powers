package com.example.catalog.wishlist.settings;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wishlists/settings")
public class WishlistSettingController {

    private final WishlistSettingService wishlistSettingService;

    public WishlistSettingController(WishlistSettingService wishlistSettingService) {
        this.wishlistSettingService = wishlistSettingService;
    }

    @GetMapping
    public List<WishlistSettingResponse> list() {
        return wishlistSettingService.list();
    }

    @GetMapping("/{id}")
    public WishlistSettingResponse get(@PathVariable long id) {
        return wishlistSettingService.get(id);
    }

    @PostMapping
    public WishlistSettingResponse create(@RequestBody WishlistSettingRequest request) {
        return wishlistSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return wishlistSettingService.countsByStatus();
    }

    @GetMapping("/badges/{categoryId}")
    public WishlistSettingBadge badge(@PathVariable long categoryId) {
        return wishlistSettingService.badge(categoryId);
    }
}
