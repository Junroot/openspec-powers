package com.example.catalog.cart.settings;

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
@RequestMapping("/carts/settings")
public class CartSettingController {

    private final CartSettingService cartSettingService;

    public CartSettingController(CartSettingService cartSettingService) {
        this.cartSettingService = cartSettingService;
    }

    @GetMapping
    public List<CartSettingResponse> list() {
        return cartSettingService.list();
    }

    @GetMapping("/{id}")
    public CartSettingResponse get(@PathVariable long id) {
        return cartSettingService.get(id);
    }

    @PostMapping
    public CartSettingResponse create(@RequestBody CartSettingRequest request) {
        return cartSettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public CartSettingResponse close(@PathVariable long id) {
        return cartSettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<CartSettingResponse> byStatus(@RequestParam String status) {
        return cartSettingService.byStatus(status);
    }

    @GetMapping("/badges/{categoryId}")
    public CartSettingBadge badge(@PathVariable long categoryId) {
        return cartSettingService.badge(categoryId);
    }
}
