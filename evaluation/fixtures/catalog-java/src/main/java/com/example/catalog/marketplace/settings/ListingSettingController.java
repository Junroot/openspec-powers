package com.example.catalog.marketplace.settings;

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
@RequestMapping("/marketplace/settings")
public class ListingSettingController {

    private final ListingSettingService listingSettingService;
    private final ListingSettingMaintenance listingSettingMaintenance;

    public ListingSettingController(ListingSettingService listingSettingService, ListingSettingMaintenance listingSettingMaintenance) {
        this.listingSettingService = listingSettingService;
        this.listingSettingMaintenance = listingSettingMaintenance;
    }

    @GetMapping
    public List<ListingSettingResponse> list() {
        return listingSettingService.list();
    }

    @GetMapping("/{id}")
    public ListingSettingResponse get(@PathVariable long id) {
        return listingSettingService.get(id);
    }

    @PostMapping
    public ListingSettingResponse create(@RequestBody ListingSettingRequest request) {
        return listingSettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return listingSettingService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public ListingSettingItemView item(@PathVariable long id) {
        return listingSettingService.itemView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return listingSettingMaintenance.expireStale(days);
    }
}
