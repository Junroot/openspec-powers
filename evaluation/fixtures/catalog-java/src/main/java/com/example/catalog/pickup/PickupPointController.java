package com.example.catalog.pickup;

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
@RequestMapping("/pickup-points")
public class PickupPointController {

    private final PickupPointService pickupPointService;
    private final PickupPointMaintenance pickupPointMaintenance;

    public PickupPointController(PickupPointService pickupPointService, PickupPointMaintenance pickupPointMaintenance) {
        this.pickupPointService = pickupPointService;
        this.pickupPointMaintenance = pickupPointMaintenance;
    }

    @GetMapping
    public List<PickupPointResponse> list() {
        return pickupPointService.list();
    }

    @GetMapping("/{id}")
    public PickupPointResponse get(@PathVariable long id) {
        return pickupPointService.get(id);
    }

    @PostMapping
    public PickupPointResponse create(@RequestBody PickupPointRequest request) {
        return pickupPointService.create(request);
    }

    @PatchMapping("/{id}/close")
    public PickupPointResponse close(@PathVariable long id) {
        return pickupPointService.close(id);
    }

    @GetMapping("/by-status")
    public List<PickupPointResponse> byStatus(@RequestParam String status) {
        return pickupPointService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public PickupPointItemView item(@PathVariable long id) {
        return pickupPointService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public PickupPointPriceView price(@PathVariable long id) {
        return pickupPointService.priceView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return pickupPointMaintenance.expireStale(days);
    }
}
