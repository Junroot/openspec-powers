package com.example.catalog.label;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/labels")
public class PrintLabelController {

    private final PrintLabelService printLabelService;
    private final PrintLabelMaintenance printLabelMaintenance;
    private final PrintLabelCatalogStats printLabelCatalogStats;

    public PrintLabelController(PrintLabelService printLabelService, PrintLabelMaintenance printLabelMaintenance, PrintLabelCatalogStats printLabelCatalogStats) {
        this.printLabelService = printLabelService;
        this.printLabelMaintenance = printLabelMaintenance;
        this.printLabelCatalogStats = printLabelCatalogStats;
    }

    @GetMapping
    public List<PrintLabelResponse> list() {
        return printLabelService.list();
    }

    @GetMapping("/{id}")
    public PrintLabelResponse get(@PathVariable long id) {
        return printLabelService.get(id);
    }

    @PostMapping
    public PrintLabelResponse create(@RequestBody PrintLabelRequest request) {
        return printLabelService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return printLabelService.countsByStatus();
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return printLabelMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return printLabelCatalogStats.countItemsFrom(minPriceCents);
    }
}
