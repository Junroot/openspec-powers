package com.example.catalog.campaign.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/campaigns/settings")
public class CampaignSettingController {

    private final CampaignSettingService campaignSettingService;
    private final CampaignSettingCatalogStats campaignSettingCatalogStats;

    public CampaignSettingController(CampaignSettingService campaignSettingService, CampaignSettingCatalogStats campaignSettingCatalogStats) {
        this.campaignSettingService = campaignSettingService;
        this.campaignSettingCatalogStats = campaignSettingCatalogStats;
    }

    @GetMapping
    public List<CampaignSettingResponse> list() {
        return campaignSettingService.list();
    }

    @GetMapping("/{id}")
    public CampaignSettingResponse get(@PathVariable long id) {
        return campaignSettingService.get(id);
    }

    @PostMapping
    public CampaignSettingResponse create(@RequestBody CampaignSettingRequest request) {
        return campaignSettingService.create(request);
    }

    @GetMapping("/recent")
    public List<CampaignSettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return campaignSettingService.recent(limit);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return campaignSettingCatalogStats.countItemsFrom(minPriceCents);
    }
}
