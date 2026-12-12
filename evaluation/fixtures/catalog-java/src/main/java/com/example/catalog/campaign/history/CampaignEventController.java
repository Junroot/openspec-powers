package com.example.catalog.campaign.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/campaigns/history")
public class CampaignEventController {

    private final CampaignEventService campaignEventService;
    private final CampaignEventMaintenance campaignEventMaintenance;
    private final CampaignEventCatalogStats campaignEventCatalogStats;

    public CampaignEventController(CampaignEventService campaignEventService, CampaignEventMaintenance campaignEventMaintenance, CampaignEventCatalogStats campaignEventCatalogStats) {
        this.campaignEventService = campaignEventService;
        this.campaignEventMaintenance = campaignEventMaintenance;
        this.campaignEventCatalogStats = campaignEventCatalogStats;
    }

    @GetMapping
    public List<CampaignEventResponse> list() {
        return campaignEventService.list();
    }

    @GetMapping("/{id}")
    public CampaignEventResponse get(@PathVariable long id) {
        return campaignEventService.get(id);
    }

    @PostMapping
    public CampaignEventResponse create(@RequestBody CampaignEventRequest request) {
        return campaignEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public CampaignEventResponse close(@PathVariable long id) {
        return campaignEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<CampaignEventResponse> byStatus(@RequestParam String status) {
        return campaignEventService.byStatus(status);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return campaignEventMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return campaignEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
