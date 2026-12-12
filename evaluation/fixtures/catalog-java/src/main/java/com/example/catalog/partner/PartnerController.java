package com.example.catalog.partner;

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
@RequestMapping("/partners")
public class PartnerController {

    private final PartnerService partnerService;
    private final PartnerMaintenance partnerMaintenance;

    public PartnerController(PartnerService partnerService, PartnerMaintenance partnerMaintenance) {
        this.partnerService = partnerService;
        this.partnerMaintenance = partnerMaintenance;
    }

    @GetMapping
    public List<PartnerResponse> list() {
        return partnerService.list();
    }

    @GetMapping("/{id}")
    public PartnerResponse get(@PathVariable long id) {
        return partnerService.get(id);
    }

    @PostMapping
    public PartnerResponse create(@RequestBody PartnerRequest request) {
        return partnerService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return partnerService.countsByStatus();
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return partnerMaintenance.expireStale(days);
    }
}
