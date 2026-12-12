package com.example.catalog.faq;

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
@RequestMapping("/faq")
public class FaqEntryController {

    private final FaqEntryService faqEntryService;

    public FaqEntryController(FaqEntryService faqEntryService) {
        this.faqEntryService = faqEntryService;
    }

    @GetMapping
    public List<FaqEntryResponse> list() {
        return faqEntryService.list();
    }

    @GetMapping("/{id}")
    public FaqEntryResponse get(@PathVariable long id) {
        return faqEntryService.get(id);
    }

    @PostMapping
    public FaqEntryResponse create(@RequestBody FaqEntryRequest request) {
        return faqEntryService.create(request);
    }

    @PatchMapping("/{id}/close")
    public FaqEntryResponse close(@PathVariable long id) {
        return faqEntryService.close(id);
    }

    @GetMapping("/by-status")
    public List<FaqEntryResponse> byStatus(@RequestParam String status) {
        return faqEntryService.byStatus(status);
    }
}
