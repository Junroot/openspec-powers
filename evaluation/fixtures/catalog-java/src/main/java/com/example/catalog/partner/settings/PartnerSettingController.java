package com.example.catalog.partner.settings;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/partners/settings")
public class PartnerSettingController {

    private final PartnerSettingService partnerSettingService;

    public PartnerSettingController(PartnerSettingService partnerSettingService) {
        this.partnerSettingService = partnerSettingService;
    }

    @GetMapping
    public List<PartnerSettingResponse> list() {
        return partnerSettingService.list();
    }

    @GetMapping("/{id}")
    public PartnerSettingResponse get(@PathVariable long id) {
        return partnerSettingService.get(id);
    }

    @PostMapping
    public PartnerSettingResponse create(@RequestBody PartnerSettingRequest request) {
        return partnerSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return partnerSettingService.countsByStatus();
    }
}
