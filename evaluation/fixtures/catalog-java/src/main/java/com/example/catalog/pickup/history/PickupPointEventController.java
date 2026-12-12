package com.example.catalog.pickup.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pickup-points/history")
public class PickupPointEventController {

    private final PickupPointEventService pickupPointEventService;

    public PickupPointEventController(PickupPointEventService pickupPointEventService) {
        this.pickupPointEventService = pickupPointEventService;
    }

    @GetMapping
    public List<PickupPointEventResponse> list() {
        return pickupPointEventService.list();
    }

    @GetMapping("/{id}")
    public PickupPointEventResponse get(@PathVariable long id) {
        return pickupPointEventService.get(id);
    }

    @PostMapping
    public PickupPointEventResponse create(@RequestBody PickupPointEventRequest request) {
        return pickupPointEventService.create(request);
    }

    @GetMapping("/recent")
    public List<PickupPointEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return pickupPointEventService.recent(limit);
    }
}
