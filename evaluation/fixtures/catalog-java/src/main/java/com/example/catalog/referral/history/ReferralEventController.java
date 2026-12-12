package com.example.catalog.referral.history;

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
@RequestMapping("/referrals/history")
public class ReferralEventController {

    private final ReferralEventService referralEventService;
    private final ReferralEventMaintenance referralEventMaintenance;

    public ReferralEventController(ReferralEventService referralEventService, ReferralEventMaintenance referralEventMaintenance) {
        this.referralEventService = referralEventService;
        this.referralEventMaintenance = referralEventMaintenance;
    }

    @GetMapping
    public List<ReferralEventResponse> list() {
        return referralEventService.list();
    }

    @GetMapping("/{id}")
    public ReferralEventResponse get(@PathVariable long id) {
        return referralEventService.get(id);
    }

    @PostMapping
    public ReferralEventResponse create(@RequestBody ReferralEventRequest request) {
        return referralEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return referralEventService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public ReferralEventItemView item(@PathVariable long id) {
        return referralEventService.itemView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return referralEventMaintenance.expireStale(days);
    }
}
