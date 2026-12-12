package com.example.catalog.localization.settings;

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
@RequestMapping("/translations/settings")
public class TranslationSettingController {

    private final TranslationSettingService translationSettingService;

    public TranslationSettingController(TranslationSettingService translationSettingService) {
        this.translationSettingService = translationSettingService;
    }

    @GetMapping
    public List<TranslationSettingResponse> list() {
        return translationSettingService.list();
    }

    @GetMapping("/{id}")
    public TranslationSettingResponse get(@PathVariable long id) {
        return translationSettingService.get(id);
    }

    @PostMapping
    public TranslationSettingResponse create(@RequestBody TranslationSettingRequest request) {
        return translationSettingService.create(request);
    }

    @PatchMapping("/{id}/close")
    public TranslationSettingResponse close(@PathVariable long id) {
        return translationSettingService.close(id);
    }

    @GetMapping("/by-status")
    public List<TranslationSettingResponse> byStatus(@RequestParam String status) {
        return translationSettingService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public TranslationSettingItemView item(@PathVariable long id) {
        return translationSettingService.itemView(id);
    }
}
