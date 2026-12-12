package com.example.catalog.storefront.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/storefronts/history")
public class StorefrontEventController {

    private final StorefrontEventService storefrontEventService;

    public StorefrontEventController(StorefrontEventService storefrontEventService) {
        this.storefrontEventService = storefrontEventService;
    }

    @GetMapping
    public List<StorefrontEventResponse> list() {
        return storefrontEventService.list();
    }

    @GetMapping("/{id}")
    public StorefrontEventResponse get(@PathVariable long id) {
        return storefrontEventService.get(id);
    }

    @PostMapping
    public StorefrontEventResponse create(@RequestBody StorefrontEventRequest request) {
        return storefrontEventService.create(request);
    }

    @GetMapping("/recent")
    public List<StorefrontEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return storefrontEventService.recent(limit);
    }
}
