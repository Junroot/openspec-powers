package com.example.catalog.compare;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/comparisons")
public class ComparisonController {

    private final ComparisonService comparisonService;
    private final ComparisonMaintenance comparisonMaintenance;

    public ComparisonController(ComparisonService comparisonService, ComparisonMaintenance comparisonMaintenance) {
        this.comparisonService = comparisonService;
        this.comparisonMaintenance = comparisonMaintenance;
    }

    @GetMapping
    public List<ComparisonResponse> list() {
        return comparisonService.list();
    }

    @GetMapping("/{id}")
    public ComparisonResponse get(@PathVariable long id) {
        return comparisonService.get(id);
    }

    @PostMapping
    public ComparisonResponse create(@RequestBody ComparisonRequest request) {
        return comparisonService.create(request);
    }

    @GetMapping("/recent")
    public List<ComparisonResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return comparisonService.recent(limit);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return comparisonMaintenance.expireStale(days);
    }
}
