package com.example.catalog.banner.settings;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/banners/settings")
public class BannerSettingController {

    private final BannerSettingService bannerSettingService;

    public BannerSettingController(BannerSettingService bannerSettingService) {
        this.bannerSettingService = bannerSettingService;
    }

    @GetMapping
    public List<BannerSettingResponse> list() {
        return bannerSettingService.list();
    }

    @GetMapping("/{id}")
    public BannerSettingResponse get(@PathVariable long id) {
        return bannerSettingService.get(id);
    }

    @PostMapping
    public BannerSettingResponse create(@RequestBody BannerSettingRequest request) {
        return bannerSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return bannerSettingService.countsByStatus();
    }
}
