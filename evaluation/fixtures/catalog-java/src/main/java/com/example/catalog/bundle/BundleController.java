package com.example.catalog.bundle;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bundles")
public class BundleController {

    private final BundleService bundleService;

    public BundleController(BundleService bundleService) {
        this.bundleService = bundleService;
    }

    @GetMapping
    public List<BundleResponse> list() {
        return bundleService.list();
    }

    @GetMapping("/{id}")
    public BundleResponse get(@PathVariable long id) {
        return bundleService.get(id);
    }

    @PostMapping
    public BundleResponse create(@RequestBody BundleRequest request) {
        return bundleService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return bundleService.countsByStatus();
    }
}
