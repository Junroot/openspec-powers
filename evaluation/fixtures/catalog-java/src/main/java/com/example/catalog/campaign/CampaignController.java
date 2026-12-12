package com.example.catalog.campaign;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/campaigns")
public class CampaignController {

    private final CampaignService campaignService;
    private final CampaignCatalogStats campaignCatalogStats;

    public CampaignController(CampaignService campaignService, CampaignCatalogStats campaignCatalogStats) {
        this.campaignService = campaignService;
        this.campaignCatalogStats = campaignCatalogStats;
    }

    @GetMapping
    public List<CampaignResponse> list() {
        return campaignService.list();
    }

    @GetMapping("/{id}")
    public CampaignResponse get(@PathVariable long id) {
        return campaignService.get(id);
    }

    @PostMapping
    public CampaignResponse create(@RequestBody CampaignRequest request) {
        return campaignService.create(request);
    }

    @GetMapping("/recent")
    public List<CampaignResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return campaignService.recent(limit);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return campaignCatalogStats.countItemsFrom(minPriceCents);
    }
}
