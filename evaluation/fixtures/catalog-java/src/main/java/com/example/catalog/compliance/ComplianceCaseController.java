package com.example.catalog.compliance;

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
@RequestMapping("/compliance")
public class ComplianceCaseController {

    private final ComplianceCaseService complianceCaseService;

    public ComplianceCaseController(ComplianceCaseService complianceCaseService) {
        this.complianceCaseService = complianceCaseService;
    }

    @GetMapping
    public List<ComplianceCaseResponse> list() {
        return complianceCaseService.list();
    }

    @GetMapping("/{id}")
    public ComplianceCaseResponse get(@PathVariable long id) {
        return complianceCaseService.get(id);
    }

    @PostMapping
    public ComplianceCaseResponse create(@RequestBody ComplianceCaseRequest request) {
        return complianceCaseService.create(request);
    }

    @PatchMapping("/{id}/close")
    public ComplianceCaseResponse close(@PathVariable long id) {
        return complianceCaseService.close(id);
    }

    @GetMapping("/by-status")
    public List<ComplianceCaseResponse> byStatus(@RequestParam String status) {
        return complianceCaseService.byStatus(status);
    }
}
