package com.example.catalog.label.history;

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
@RequestMapping("/labels/history")
public class PrintLabelEventController {

    private final PrintLabelEventService printLabelEventService;
    private final PrintLabelEventCatalogStats printLabelEventCatalogStats;

    public PrintLabelEventController(PrintLabelEventService printLabelEventService, PrintLabelEventCatalogStats printLabelEventCatalogStats) {
        this.printLabelEventService = printLabelEventService;
        this.printLabelEventCatalogStats = printLabelEventCatalogStats;
    }

    @GetMapping
    public List<PrintLabelEventResponse> list() {
        return printLabelEventService.list();
    }

    @GetMapping("/{id}")
    public PrintLabelEventResponse get(@PathVariable long id) {
        return printLabelEventService.get(id);
    }

    @PostMapping
    public PrintLabelEventResponse create(@RequestBody PrintLabelEventRequest request) {
        return printLabelEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return printLabelEventService.archiveOlderThan(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return printLabelEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
