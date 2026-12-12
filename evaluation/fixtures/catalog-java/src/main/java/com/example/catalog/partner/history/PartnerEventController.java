package com.example.catalog.partner.history;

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
@RequestMapping("/partners/history")
public class PartnerEventController {

    private final PartnerEventService partnerEventService;

    public PartnerEventController(PartnerEventService partnerEventService) {
        this.partnerEventService = partnerEventService;
    }

    @GetMapping
    public List<PartnerEventResponse> list() {
        return partnerEventService.list();
    }

    @GetMapping("/{id}")
    public PartnerEventResponse get(@PathVariable long id) {
        return partnerEventService.get(id);
    }

    @PostMapping
    public PartnerEventResponse create(@RequestBody PartnerEventRequest request) {
        return partnerEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return partnerEventService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public PartnerEventItemView item(@PathVariable long id) {
        return partnerEventService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public PartnerEventPriceView price(@PathVariable long id) {
        return partnerEventService.priceView(id);
    }
}
