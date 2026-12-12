package com.example.catalog.localization;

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
@RequestMapping("/translations")
public class TranslationController {

    private final TranslationService translationService;

    public TranslationController(TranslationService translationService) {
        this.translationService = translationService;
    }

    @GetMapping
    public List<TranslationResponse> list() {
        return translationService.list();
    }

    @GetMapping("/{id}")
    public TranslationResponse get(@PathVariable long id) {
        return translationService.get(id);
    }

    @PostMapping
    public TranslationResponse create(@RequestBody TranslationRequest request) {
        return translationService.create(request);
    }

    @PatchMapping("/{id}/close")
    public TranslationResponse close(@PathVariable long id) {
        return translationService.close(id);
    }

    @GetMapping("/by-status")
    public List<TranslationResponse> byStatus(@RequestParam String status) {
        return translationService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public TranslationItemView item(@PathVariable long id) {
        return translationService.itemView(id);
    }
}
