package com.example.catalog.giftwrap;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gift-wraps")
public class GiftWrapController {

    private final GiftWrapService giftWrapService;

    public GiftWrapController(GiftWrapService giftWrapService) {
        this.giftWrapService = giftWrapService;
    }

    @GetMapping
    public List<GiftWrapResponse> list() {
        return giftWrapService.list();
    }

    @GetMapping("/{id}")
    public GiftWrapResponse get(@PathVariable long id) {
        return giftWrapService.get(id);
    }

    @PostMapping
    public GiftWrapResponse create(@RequestBody GiftWrapRequest request) {
        return giftWrapService.create(request);
    }

    @GetMapping("/recent")
    public List<GiftWrapResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return giftWrapService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public GiftWrapItemView item(@PathVariable long id) {
        return giftWrapService.itemView(id);
    }
}
