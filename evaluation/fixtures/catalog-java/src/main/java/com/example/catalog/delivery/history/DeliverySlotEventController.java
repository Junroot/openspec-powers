package com.example.catalog.delivery.history;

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
@RequestMapping("/delivery-slots/history")
public class DeliverySlotEventController {

    private final DeliverySlotEventService deliverySlotEventService;
    private final DeliverySlotEventCatalogStats deliverySlotEventCatalogStats;

    public DeliverySlotEventController(DeliverySlotEventService deliverySlotEventService, DeliverySlotEventCatalogStats deliverySlotEventCatalogStats) {
        this.deliverySlotEventService = deliverySlotEventService;
        this.deliverySlotEventCatalogStats = deliverySlotEventCatalogStats;
    }

    @GetMapping
    public List<DeliverySlotEventResponse> list() {
        return deliverySlotEventService.list();
    }

    @GetMapping("/{id}")
    public DeliverySlotEventResponse get(@PathVariable long id) {
        return deliverySlotEventService.get(id);
    }

    @PostMapping
    public DeliverySlotEventResponse create(@RequestBody DeliverySlotEventRequest request) {
        return deliverySlotEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return deliverySlotEventService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public DeliverySlotEventItemView item(@PathVariable long id) {
        return deliverySlotEventService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public DeliverySlotEventPriceView price(@PathVariable long id) {
        return deliverySlotEventService.priceView(id);
    }

    @GetMapping("/catalog-count")
    public long catalogCount(@RequestParam(defaultValue = "0") long minPriceCents) {
        return deliverySlotEventCatalogStats.countItemsFrom(minPriceCents);
    }
}
