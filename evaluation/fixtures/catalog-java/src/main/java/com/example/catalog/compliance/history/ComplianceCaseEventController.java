package com.example.catalog.compliance.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/compliance/history")
public class ComplianceCaseEventController {

    private final ComplianceCaseEventService complianceCaseEventService;

    public ComplianceCaseEventController(ComplianceCaseEventService complianceCaseEventService) {
        this.complianceCaseEventService = complianceCaseEventService;
    }

    @GetMapping
    public List<ComplianceCaseEventResponse> list() {
        return complianceCaseEventService.list();
    }

    @GetMapping("/{id}")
    public ComplianceCaseEventResponse get(@PathVariable long id) {
        return complianceCaseEventService.get(id);
    }

    @PostMapping
    public ComplianceCaseEventResponse create(@RequestBody ComplianceCaseEventRequest request) {
        return complianceCaseEventService.create(request);
    }

    @GetMapping("/recent")
    public List<ComplianceCaseEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return complianceCaseEventService.recent(limit);
    }
}
