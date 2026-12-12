package com.example.catalog.content;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/content")
public class ContentPageController {

    private final ContentPageService contentPageService;

    public ContentPageController(ContentPageService contentPageService) {
        this.contentPageService = contentPageService;
    }

    @GetMapping
    public List<ContentPageResponse> list() {
        return contentPageService.list();
    }

    @GetMapping("/{id}")
    public ContentPageResponse get(@PathVariable long id) {
        return contentPageService.get(id);
    }

    @PostMapping
    public ContentPageResponse create(@RequestBody ContentPageRequest request) {
        return contentPageService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return contentPageService.countsByStatus();
    }
}
