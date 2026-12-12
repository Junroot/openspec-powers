package com.example.catalog.seo;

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
@RequestMapping("/seo")
public class SeoEntryController {

    private final SeoEntryService seoEntryService;

    public SeoEntryController(SeoEntryService seoEntryService) {
        this.seoEntryService = seoEntryService;
    }

    @GetMapping
    public List<SeoEntryResponse> list() {
        return seoEntryService.list();
    }

    @GetMapping("/{id}")
    public SeoEntryResponse get(@PathVariable long id) {
        return seoEntryService.get(id);
    }

    @PostMapping
    public SeoEntryResponse create(@RequestBody SeoEntryRequest request) {
        return seoEntryService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return seoEntryService.archiveOlderThan(days);
    }
}
