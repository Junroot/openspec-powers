package com.example.catalog.support;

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
@RequestMapping("/support")
public class SupportTicketController {

    private final SupportTicketService supportTicketService;
    private final SupportTicketMaintenance supportTicketMaintenance;
    private final SupportTicketCatalogStats supportTicketCatalogStats;

    public SupportTicketController(SupportTicketService supportTicketService, SupportTicketMaintenance supportTicketMaintenance, SupportTicketCatalogStats supportTicketCatalogStats) {
        this.supportTicketService = supportTicketService;
        this.supportTicketMaintenance = supportTicketMaintenance;
        this.supportTicketCatalogStats = supportTicketCatalogStats;
    }

    @GetMapping
    public List<SupportTicketResponse> list() {
        return supportTicketService.list();
    }

    @GetMapping("/{id}")
    public SupportTicketResponse get(@PathVariable long id) {
        return supportTicketService.get(id);
    }

    @PostMapping
    public SupportTicketResponse create(@RequestBody SupportTicketRequest request) {
        return supportTicketService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return supportTicketService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public SupportTicketItemView item(@PathVariable long id) {
        return supportTicketService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public SupportTicketPriceView price(@PathVariable long id) {
        return supportTicketService.priceView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return supportTicketMaintenance.expireStale(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return supportTicketCatalogStats.countItemsFrom(minPriceCents);
    }
}
