package com.example.catalog.content.history;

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
@RequestMapping("/content/history")
public class ContentPageEventController {

    private final ContentPageEventService contentPageEventService;

    public ContentPageEventController(ContentPageEventService contentPageEventService) {
        this.contentPageEventService = contentPageEventService;
    }

    @GetMapping
    public List<ContentPageEventResponse> list() {
        return contentPageEventService.list();
    }

    @GetMapping("/{id}")
    public ContentPageEventResponse get(@PathVariable long id) {
        return contentPageEventService.get(id);
    }

    @PostMapping
    public ContentPageEventResponse create(@RequestBody ContentPageEventRequest request) {
        return contentPageEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return contentPageEventService.archiveOlderThan(days);
    }
}
