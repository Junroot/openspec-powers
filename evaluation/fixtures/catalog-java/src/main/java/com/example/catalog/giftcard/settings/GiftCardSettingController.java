package com.example.catalog.giftcard.settings;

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
@RequestMapping("/gift-cards/settings")
public class GiftCardSettingController {

    private final GiftCardSettingService giftCardSettingService;

    public GiftCardSettingController(GiftCardSettingService giftCardSettingService) {
        this.giftCardSettingService = giftCardSettingService;
    }

    @GetMapping
    public List<GiftCardSettingResponse> list() {
        return giftCardSettingService.list();
    }

    @GetMapping("/{id}")
    public GiftCardSettingResponse get(@PathVariable long id) {
        return giftCardSettingService.get(id);
    }

    @PostMapping
    public GiftCardSettingResponse create(@RequestBody GiftCardSettingRequest request) {
        return giftCardSettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return giftCardSettingService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public GiftCardSettingItemView item(@PathVariable long id) {
        return giftCardSettingService.itemView(id);
    }
}
