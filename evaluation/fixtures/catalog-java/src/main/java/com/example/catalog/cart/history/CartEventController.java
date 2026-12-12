package com.example.catalog.cart.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/carts/history")
public class CartEventController {

    private final CartEventService cartEventService;
    private final CartEventMaintenance cartEventMaintenance;

    public CartEventController(CartEventService cartEventService, CartEventMaintenance cartEventMaintenance) {
        this.cartEventService = cartEventService;
        this.cartEventMaintenance = cartEventMaintenance;
    }

    @GetMapping
    public List<CartEventResponse> list() {
        return cartEventService.list();
    }

    @GetMapping("/{id}")
    public CartEventResponse get(@PathVariable long id) {
        return cartEventService.get(id);
    }

    @PostMapping
    public CartEventResponse create(@RequestBody CartEventRequest request) {
        return cartEventService.create(request);
    }

    @GetMapping("/recent")
    public List<CartEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return cartEventService.recent(limit);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return cartEventMaintenance.expireStale(days);
    }
}
