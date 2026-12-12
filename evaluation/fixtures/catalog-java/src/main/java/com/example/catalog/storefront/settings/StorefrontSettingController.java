package com.example.catalog.storefront.settings;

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
@RequestMapping("/storefronts/settings")
public class StorefrontSettingController {

    private final StorefrontSettingService storefrontSettingService;

    public StorefrontSettingController(StorefrontSettingService storefrontSettingService) {
        this.storefrontSettingService = storefrontSettingService;
    }

    @GetMapping
    public List<StorefrontSettingResponse> list() {
        return storefrontSettingService.list();
    }

    @GetMapping("/{id}")
    public StorefrontSettingResponse get(@PathVariable long id) {
        return storefrontSettingService.get(id);
    }

    @PostMapping
    public StorefrontSettingResponse create(@RequestBody StorefrontSettingRequest request) {
        return storefrontSettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public StorefrontSettingResponse close(@PathVariable long id) {
        return storefrontSettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<StorefrontSettingResponse> byStatus(@RequestParam String status) {
        return storefrontSettingService.byStatus(status);
    }
}
