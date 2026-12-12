package com.example.catalog.banner.history;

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
@RequestMapping("/banners/history")
public class BannerEventController {

    private final BannerEventService bannerEventService;

    public BannerEventController(BannerEventService bannerEventService) {
        this.bannerEventService = bannerEventService;
    }

    @GetMapping
    public List<BannerEventResponse> list() {
        return bannerEventService.list();
    }

    @GetMapping("/{id}")
    public BannerEventResponse get(@PathVariable long id) {
        return bannerEventService.get(id);
    }

    @PostMapping
    public BannerEventResponse create(@RequestBody BannerEventRequest request) {
        return bannerEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return bannerEventService.archiveOlderThan(days);
    }
}
