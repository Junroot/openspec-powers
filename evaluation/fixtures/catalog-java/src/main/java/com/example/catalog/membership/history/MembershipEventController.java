package com.example.catalog.membership.history;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/memberships/history")
public class MembershipEventController {

    private final MembershipEventService membershipEventService;

    public MembershipEventController(MembershipEventService membershipEventService) {
        this.membershipEventService = membershipEventService;
    }

    @GetMapping
    public List<MembershipEventResponse> list() {
        return membershipEventService.list();
    }

    @GetMapping("/{id}")
    public MembershipEventResponse get(@PathVariable long id) {
        return membershipEventService.get(id);
    }

    @PostMapping
    public MembershipEventResponse create(@RequestBody MembershipEventRequest request) {
        return membershipEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return membershipEventService.countsByStatus();
    }
}
