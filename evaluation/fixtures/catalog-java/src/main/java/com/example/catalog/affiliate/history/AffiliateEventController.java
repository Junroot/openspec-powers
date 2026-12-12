package com.example.catalog.affiliate.history;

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
@RequestMapping("/affiliates/history")
public class AffiliateEventController {

    private final AffiliateEventService affiliateEventService;
    private final AffiliateEventMaintenance affiliateEventMaintenance;

    public AffiliateEventController(AffiliateEventService affiliateEventService, AffiliateEventMaintenance affiliateEventMaintenance) {
        this.affiliateEventService = affiliateEventService;
        this.affiliateEventMaintenance = affiliateEventMaintenance;
    }

    @GetMapping
    public List<AffiliateEventResponse> list() {
        return affiliateEventService.list();
    }

    @GetMapping("/{id}")
    public AffiliateEventResponse get(@PathVariable long id) {
        return affiliateEventService.get(id);
    }

    @PostMapping
    public AffiliateEventResponse create(@RequestBody AffiliateEventRequest request) {
        return affiliateEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public AffiliateEventResponse close(@PathVariable long id) {
        return affiliateEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<AffiliateEventResponse> byStatus(@RequestParam String status) {
        return affiliateEventService.byStatus(status);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return affiliateEventMaintenance.expireStale(days);
    }
}
