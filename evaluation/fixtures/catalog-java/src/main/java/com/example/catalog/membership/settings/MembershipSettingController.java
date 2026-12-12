package com.example.catalog.membership.settings;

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
@RequestMapping("/memberships/settings")
public class MembershipSettingController {

    private final MembershipSettingService membershipSettingService;
    private final MembershipSettingMaintenance membershipSettingMaintenance;

    public MembershipSettingController(MembershipSettingService membershipSettingService, MembershipSettingMaintenance membershipSettingMaintenance) {
        this.membershipSettingService = membershipSettingService;
        this.membershipSettingMaintenance = membershipSettingMaintenance;
    }

    @GetMapping
    public List<MembershipSettingResponse> list() {
        return membershipSettingService.list();
    }

    @GetMapping("/{id}")
    public MembershipSettingResponse get(@PathVariable long id) {
        return membershipSettingService.get(id);
    }

    @PostMapping
    public MembershipSettingResponse create(@RequestBody MembershipSettingRequest request) {
        return membershipSettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return membershipSettingService.archiveOlderThan(days);
    }

    @GetMapping("/badges/{categoryId}")
    public MembershipSettingBadge badge(@PathVariable long categoryId) {
        return membershipSettingService.badge(categoryId);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return membershipSettingMaintenance.expireStale(days);
    }
}
