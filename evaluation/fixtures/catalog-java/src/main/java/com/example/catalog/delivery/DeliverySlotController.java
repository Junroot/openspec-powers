package com.example.catalog.delivery;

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
@RequestMapping("/delivery-slots")
public class DeliverySlotController {

    private final DeliverySlotService deliverySlotService;
    private final DeliverySlotCatalogStats deliverySlotCatalogStats;

    public DeliverySlotController(DeliverySlotService deliverySlotService, DeliverySlotCatalogStats deliverySlotCatalogStats) {
        this.deliverySlotService = deliverySlotService;
        this.deliverySlotCatalogStats = deliverySlotCatalogStats;
    }

    @GetMapping
    public List<DeliverySlotResponse> list() {
        return deliverySlotService.list();
    }

    @GetMapping("/{id}")
    public DeliverySlotResponse get(@PathVariable long id) {
        return deliverySlotService.get(id);
    }

    @PostMapping
    public DeliverySlotResponse create(@RequestBody DeliverySlotRequest request) {
        return deliverySlotService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return deliverySlotService.archiveOlderThan(days);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return deliverySlotCatalogStats.countItemsFrom(minPriceCents);
    }
}
