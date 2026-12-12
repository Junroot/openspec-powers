package com.example.catalog.media.history;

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
@RequestMapping("/media/history")
public class MediaAssetEventController {

    private final MediaAssetEventService mediaAssetEventService;

    public MediaAssetEventController(MediaAssetEventService mediaAssetEventService) {
        this.mediaAssetEventService = mediaAssetEventService;
    }

    @GetMapping
    public List<MediaAssetEventResponse> list() {
        return mediaAssetEventService.list();
    }

    @GetMapping("/{id}")
    public MediaAssetEventResponse get(@PathVariable long id) {
        return mediaAssetEventService.get(id);
    }

    @PostMapping
    public MediaAssetEventResponse create(@RequestBody MediaAssetEventRequest request) {
        return mediaAssetEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public MediaAssetEventResponse close(@PathVariable long id) {
        return mediaAssetEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<MediaAssetEventResponse> byStatus(@RequestParam String status) {
        return mediaAssetEventService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public MediaAssetEventItemView item(@PathVariable long id) {
        return mediaAssetEventService.itemView(id);
    }
}
