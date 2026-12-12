package com.example.catalog.waitlist;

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
@RequestMapping("/waitlists")
public class WaitlistController {

    private final WaitlistService waitlistService;
    private final WaitlistCatalogStats waitlistCatalogStats;

    public WaitlistController(WaitlistService waitlistService, WaitlistCatalogStats waitlistCatalogStats) {
        this.waitlistService = waitlistService;
        this.waitlistCatalogStats = waitlistCatalogStats;
    }

    @GetMapping
    public List<WaitlistResponse> list() {
        return waitlistService.list();
    }

    @GetMapping("/{id}")
    public WaitlistResponse get(@PathVariable long id) {
        return waitlistService.get(id);
    }

    @PostMapping
    public WaitlistResponse create(@RequestBody WaitlistRequest request) {
        return waitlistService.create(request);
    }

    @PatchMapping("/{id}/close")
    public WaitlistResponse close(@PathVariable long id) {
        return waitlistService.close(id);
    }

    @GetMapping("/by-status")
    public List<WaitlistResponse> byStatus(@RequestParam String status) {
        return waitlistService.byStatus(status);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return waitlistCatalogStats.countItemsFrom(minPriceCents);
    }
}
