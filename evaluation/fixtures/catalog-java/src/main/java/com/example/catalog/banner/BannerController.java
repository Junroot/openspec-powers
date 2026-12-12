package com.example.catalog.banner;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/banners")
public class BannerController {

    private final BannerService bannerService;
    private final BannerMaintenance bannerMaintenance;

    public BannerController(BannerService bannerService, BannerMaintenance bannerMaintenance) {
        this.bannerService = bannerService;
        this.bannerMaintenance = bannerMaintenance;
    }

    @GetMapping
    public List<BannerResponse> list() {
        return bannerService.list();
    }

    @GetMapping("/{id}")
    public BannerResponse get(@PathVariable long id) {
        return bannerService.get(id);
    }

    @PostMapping
    public BannerResponse create(@RequestBody BannerRequest request) {
        return bannerService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return bannerService.countsByStatus();
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return bannerMaintenance.expireStale(days);
    }
}
