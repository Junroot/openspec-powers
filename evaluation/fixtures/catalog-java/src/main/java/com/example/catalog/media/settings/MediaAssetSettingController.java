package com.example.catalog.media.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/media/settings")
public class MediaAssetSettingController {

    private final MediaAssetSettingService mediaAssetSettingService;

    public MediaAssetSettingController(MediaAssetSettingService mediaAssetSettingService) {
        this.mediaAssetSettingService = mediaAssetSettingService;
    }

    @GetMapping
    public List<MediaAssetSettingResponse> list() {
        return mediaAssetSettingService.list();
    }

    @GetMapping("/{id}")
    public MediaAssetSettingResponse get(@PathVariable long id) {
        return mediaAssetSettingService.get(id);
    }

    @PostMapping
    public MediaAssetSettingResponse create(@RequestBody MediaAssetSettingRequest request) {
        return mediaAssetSettingService.create(request);
    }

    @GetMapping("/recent")
    public List<MediaAssetSettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return mediaAssetSettingService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public MediaAssetSettingItemView item(@PathVariable long id) {
        return mediaAssetSettingService.itemView(id);
    }

    @GetMapping("/badges/{categoryId}")
    public MediaAssetSettingBadge badge(@PathVariable long categoryId) {
        return mediaAssetSettingService.badge(categoryId);
    }
}
