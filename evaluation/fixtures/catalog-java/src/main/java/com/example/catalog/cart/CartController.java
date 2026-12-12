package com.example.catalog.cart;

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
@RequestMapping("/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public List<CartResponse> list() {
        return cartService.list();
    }

    @GetMapping("/{id}")
    public CartResponse get(@PathVariable long id) {
        return cartService.get(id);
    }

    @PostMapping
    public CartResponse create(@RequestBody CartRequest request) {
        return cartService.create(request);
    }

    @PatchMapping("/{id}/close")
    public CartResponse close(@PathVariable long id) {
        return cartService.close(id);
    }

    @GetMapping("/by-status")
    public List<CartResponse> byStatus(@RequestParam String status) {
        return cartService.byStatus(status);
    }
}
