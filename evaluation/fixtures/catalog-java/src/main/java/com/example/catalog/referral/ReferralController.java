package com.example.catalog.referral;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/referrals")
public class ReferralController {

    private final ReferralService referralService;

    public ReferralController(ReferralService referralService) {
        this.referralService = referralService;
    }

    @GetMapping
    public List<ReferralResponse> list() {
        return referralService.list();
    }

    @GetMapping("/{id}")
    public ReferralResponse get(@PathVariable long id) {
        return referralService.get(id);
    }

    @PostMapping
    public ReferralResponse create(@RequestBody ReferralRequest request) {
        return referralService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return referralService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public ReferralItemView item(@PathVariable long id) {
        return referralService.itemView(id);
    }

    @GetMapping("/badges/{categoryId}")
    public ReferralBadge badge(@PathVariable long categoryId) {
        return referralService.badge(categoryId);
    }
}
