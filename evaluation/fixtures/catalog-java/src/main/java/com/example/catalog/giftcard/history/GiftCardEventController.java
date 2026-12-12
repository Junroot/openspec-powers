package com.example.catalog.giftcard.history;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gift-cards/history")
public class GiftCardEventController {

    private final GiftCardEventService giftCardEventService;

    public GiftCardEventController(GiftCardEventService giftCardEventService) {
        this.giftCardEventService = giftCardEventService;
    }

    @GetMapping
    public List<GiftCardEventResponse> list() {
        return giftCardEventService.list();
    }

    @GetMapping("/{id}")
    public GiftCardEventResponse get(@PathVariable long id) {
        return giftCardEventService.get(id);
    }

    @PostMapping
    public GiftCardEventResponse create(@RequestBody GiftCardEventRequest request) {
        return giftCardEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return giftCardEventService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public GiftCardEventItemView item(@PathVariable long id) {
        return giftCardEventService.itemView(id);
    }
}
