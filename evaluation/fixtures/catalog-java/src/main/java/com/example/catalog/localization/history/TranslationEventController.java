package com.example.catalog.localization.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/translations/history")
public class TranslationEventController {

    private final TranslationEventService translationEventService;
    private final TranslationEventMaintenance translationEventMaintenance;

    public TranslationEventController(TranslationEventService translationEventService, TranslationEventMaintenance translationEventMaintenance) {
        this.translationEventService = translationEventService;
        this.translationEventMaintenance = translationEventMaintenance;
    }

    @GetMapping
    public List<TranslationEventResponse> list() {
        return translationEventService.list();
    }

    @GetMapping("/{id}")
    public TranslationEventResponse get(@PathVariable long id) {
        return translationEventService.get(id);
    }

    @PostMapping
    public TranslationEventResponse create(@RequestBody TranslationEventRequest request) {
        return translationEventService.create(request);
    }

    @GetMapping("/recent")
    public List<TranslationEventResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return translationEventService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public TranslationEventItemView item(@PathVariable long id) {
        return translationEventService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public TranslationEventPriceView price(@PathVariable long id) {
        return translationEventService.priceView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return translationEventMaintenance.expireStale(days);
    }
}
