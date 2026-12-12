package com.example.catalog.faq.settings;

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
@RequestMapping("/faq/settings")
public class FaqEntrySettingController {

    private final FaqEntrySettingService faqEntrySettingService;

    public FaqEntrySettingController(FaqEntrySettingService faqEntrySettingService) {
        this.faqEntrySettingService = faqEntrySettingService;
    }

    @GetMapping
    public List<FaqEntrySettingResponse> list() {
        return faqEntrySettingService.list();
    }

    @GetMapping("/{id}")
    public FaqEntrySettingResponse get(@PathVariable long id) {
        return faqEntrySettingService.get(id);
    }

    @PostMapping
    public FaqEntrySettingResponse create(@RequestBody FaqEntrySettingRequest request) {
        return faqEntrySettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public FaqEntrySettingResponse close(@PathVariable long id) {
        return faqEntrySettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<FaqEntrySettingResponse> byStatus(@RequestParam String status) {
        return faqEntrySettingService.byStatus(status);
    }
}
