package com.example.catalog.bundle.history;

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
@RequestMapping("/bundles/history")
public class BundleEventController {

    private final BundleEventService bundleEventService;
    private final BundleEventMaintenance bundleEventMaintenance;

    public BundleEventController(BundleEventService bundleEventService, BundleEventMaintenance bundleEventMaintenance) {
        this.bundleEventService = bundleEventService;
        this.bundleEventMaintenance = bundleEventMaintenance;
    }

    @GetMapping
    public List<BundleEventResponse> list() {
        return bundleEventService.list();
    }

    @GetMapping("/{id}")
    public BundleEventResponse get(@PathVariable long id) {
        return bundleEventService.get(id);
    }

    @PostMapping
    public BundleEventResponse create(@RequestBody BundleEventRequest request) {
        return bundleEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return bundleEventService.archiveOlderThan(days);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return bundleEventMaintenance.expireStale(days);
    }
}
