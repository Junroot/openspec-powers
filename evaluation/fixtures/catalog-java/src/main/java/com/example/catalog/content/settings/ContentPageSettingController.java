package com.example.catalog.content.settings;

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
@RequestMapping("/content/settings")
public class ContentPageSettingController {

    private final ContentPageSettingService contentPageSettingService;
    private final ContentPageSettingMaintenance contentPageSettingMaintenance;

    public ContentPageSettingController(ContentPageSettingService contentPageSettingService, ContentPageSettingMaintenance contentPageSettingMaintenance) {
        this.contentPageSettingService = contentPageSettingService;
        this.contentPageSettingMaintenance = contentPageSettingMaintenance;
    }

    @GetMapping
    public List<ContentPageSettingResponse> list() {
        return contentPageSettingService.list();
    }

    @GetMapping("/{id}")
    public ContentPageSettingResponse get(@PathVariable long id) {
        return contentPageSettingService.get(id);
    }

    @PostMapping
    public ContentPageSettingResponse create(@RequestBody ContentPageSettingRequest request) {
        return contentPageSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return contentPageSettingService.countsByStatus();
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return contentPageSettingMaintenance.expireStale(days);
    }
}
