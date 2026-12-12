package com.example.catalog.storefront;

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
@RequestMapping("/storefronts")
public class StorefrontController {

    private final StorefrontService storefrontService;
    private final StorefrontMaintenance storefrontMaintenance;

    public StorefrontController(StorefrontService storefrontService, StorefrontMaintenance storefrontMaintenance) {
        this.storefrontService = storefrontService;
        this.storefrontMaintenance = storefrontMaintenance;
    }

    @GetMapping
    public List<StorefrontResponse> list() {
        return storefrontService.list();
    }

    @GetMapping("/{id}")
    public StorefrontResponse get(@PathVariable long id) {
        return storefrontService.get(id);
    }

    @PostMapping
    public StorefrontResponse create(@RequestBody StorefrontRequest request) {
        return storefrontService.create(request);
    }

    @PatchMapping("/{id}/close")
    public StorefrontResponse close(@PathVariable long id) {
        return storefrontService.close(id);
    }

    @GetMapping("/by-status")
    public List<StorefrontResponse> byStatus(@RequestParam String status) {
        return storefrontService.byStatus(status);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return storefrontMaintenance.expireStale(days);
    }
}
