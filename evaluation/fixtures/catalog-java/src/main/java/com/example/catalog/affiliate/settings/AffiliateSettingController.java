package com.example.catalog.affiliate.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/affiliates/settings")
public class AffiliateSettingController {

    private final AffiliateSettingService affiliateSettingService;

    public AffiliateSettingController(AffiliateSettingService affiliateSettingService) {
        this.affiliateSettingService = affiliateSettingService;
    }

    @GetMapping
    public List<AffiliateSettingResponse> list() {
        return affiliateSettingService.list();
    }

    @GetMapping("/{id}")
    public AffiliateSettingResponse get(@PathVariable long id) {
        return affiliateSettingService.get(id);
    }

    @PostMapping
    public AffiliateSettingResponse create(@RequestBody AffiliateSettingRequest request) {
        return affiliateSettingService.create(request);
    }

    @GetMapping("/recent")
    public List<AffiliateSettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return affiliateSettingService.recent(limit);
    }
}
