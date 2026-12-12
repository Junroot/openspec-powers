package com.example.catalog.media;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/media")
public class MediaAssetController {

    private final MediaAssetService mediaAssetService;
    private final MediaAssetMaintenance mediaAssetMaintenance;

    public MediaAssetController(MediaAssetService mediaAssetService, MediaAssetMaintenance mediaAssetMaintenance) {
        this.mediaAssetService = mediaAssetService;
        this.mediaAssetMaintenance = mediaAssetMaintenance;
    }

    @GetMapping
    public List<MediaAssetResponse> list() {
        return mediaAssetService.list();
    }

    @GetMapping("/{id}")
    public MediaAssetResponse get(@PathVariable long id) {
        return mediaAssetService.get(id);
    }

    @PostMapping
    public MediaAssetResponse create(@RequestBody MediaAssetRequest request) {
        return mediaAssetService.create(request);
    }

    @GetMapping("/recent")
    public List<MediaAssetResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return mediaAssetService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public MediaAssetItemView item(@PathVariable long id) {
        return mediaAssetService.itemView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return mediaAssetMaintenance.expireStale(days);
    }
}
