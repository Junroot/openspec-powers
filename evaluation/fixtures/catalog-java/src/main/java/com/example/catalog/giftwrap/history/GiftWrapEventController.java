package com.example.catalog.giftwrap.history;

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
@RequestMapping("/gift-wraps/history")
public class GiftWrapEventController {

    private final GiftWrapEventService giftWrapEventService;

    public GiftWrapEventController(GiftWrapEventService giftWrapEventService) {
        this.giftWrapEventService = giftWrapEventService;
    }

    @GetMapping
    public List<GiftWrapEventResponse> list() {
        return giftWrapEventService.list();
    }

    @GetMapping("/{id}")
    public GiftWrapEventResponse get(@PathVariable long id) {
        return giftWrapEventService.get(id);
    }

    @PostMapping
    public GiftWrapEventResponse create(@RequestBody GiftWrapEventRequest request) {
        return giftWrapEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public GiftWrapEventResponse close(@PathVariable long id) {
        return giftWrapEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<GiftWrapEventResponse> byStatus(@RequestParam String status) {
        return giftWrapEventService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public GiftWrapEventItemView item(@PathVariable long id) {
        return giftWrapEventService.itemView(id);
    }
}
