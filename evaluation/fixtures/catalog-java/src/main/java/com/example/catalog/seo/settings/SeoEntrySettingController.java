package com.example.catalog.seo.settings;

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
@RequestMapping("/seo/settings")
public class SeoEntrySettingController {

    private final SeoEntrySettingService seoEntrySettingService;

    public SeoEntrySettingController(SeoEntrySettingService seoEntrySettingService) {
        this.seoEntrySettingService = seoEntrySettingService;
    }

    @GetMapping
    public List<SeoEntrySettingResponse> list() {
        return seoEntrySettingService.list();
    }

    @GetMapping("/{id}")
    public SeoEntrySettingResponse get(@PathVariable long id) {
        return seoEntrySettingService.get(id);
    }

    @PostMapping
    public SeoEntrySettingResponse create(@RequestBody SeoEntrySettingRequest request) {
        return seoEntrySettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return seoEntrySettingService.archiveOlderThan(days);
    }
}
