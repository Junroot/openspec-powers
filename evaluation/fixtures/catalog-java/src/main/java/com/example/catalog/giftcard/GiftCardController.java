package com.example.catalog.giftcard;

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
@RequestMapping("/gift-cards")
public class GiftCardController {

    private final GiftCardService giftCardService;
    private final GiftCardMaintenance giftCardMaintenance;

    public GiftCardController(GiftCardService giftCardService, GiftCardMaintenance giftCardMaintenance) {
        this.giftCardService = giftCardService;
        this.giftCardMaintenance = giftCardMaintenance;
    }

    @GetMapping
    public List<GiftCardResponse> list() {
        return giftCardService.list();
    }

    @GetMapping("/{id}")
    public GiftCardResponse get(@PathVariable long id) {
        return giftCardService.get(id);
    }

    @PostMapping
    public GiftCardResponse create(@RequestBody GiftCardRequest request) {
        return giftCardService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return giftCardService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public GiftCardItemView item(@PathVariable long id) {
        return giftCardService.itemView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return giftCardMaintenance.expireStale(days);
    }
}
