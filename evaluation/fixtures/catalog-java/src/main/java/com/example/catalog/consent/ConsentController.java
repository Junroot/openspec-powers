package com.example.catalog.consent;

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
@RequestMapping("/consents")
public class ConsentController {

    private final ConsentService consentService;
    private final ConsentMaintenance consentMaintenance;

    public ConsentController(ConsentService consentService, ConsentMaintenance consentMaintenance) {
        this.consentService = consentService;
        this.consentMaintenance = consentMaintenance;
    }

    @GetMapping
    public List<ConsentResponse> list() {
        return consentService.list();
    }

    @GetMapping("/{id}")
    public ConsentResponse get(@PathVariable long id) {
        return consentService.get(id);
    }

    @PostMapping
    public ConsentResponse create(@RequestBody ConsentRequest request) {
        return consentService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return consentService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public ConsentItemView item(@PathVariable long id) {
        return consentService.itemView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return consentMaintenance.expireStale(days);
    }
}
