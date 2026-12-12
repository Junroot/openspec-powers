package com.example.catalog.referral.settings;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/referrals/settings")
public class ReferralSettingController {

    private final ReferralSettingService referralSettingService;

    public ReferralSettingController(ReferralSettingService referralSettingService) {
        this.referralSettingService = referralSettingService;
    }

    @GetMapping
    public List<ReferralSettingResponse> list() {
        return referralSettingService.list();
    }

    @GetMapping("/{id}")
    public ReferralSettingResponse get(@PathVariable long id) {
        return referralSettingService.get(id);
    }

    @PostMapping
    public ReferralSettingResponse create(@RequestBody ReferralSettingRequest request) {
        return referralSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return referralSettingService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public ReferralSettingItemView item(@PathVariable long id) {
        return referralSettingService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public ReferralSettingPriceView price(@PathVariable long id) {
        return referralSettingService.priceView(id);
    }
}
