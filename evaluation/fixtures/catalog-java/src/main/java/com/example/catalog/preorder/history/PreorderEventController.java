package com.example.catalog.preorder.history;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/preorders/history")
public class PreorderEventController {

    private final PreorderEventService preorderEventService;

    public PreorderEventController(PreorderEventService preorderEventService) {
        this.preorderEventService = preorderEventService;
    }

    @GetMapping
    public List<PreorderEventResponse> list() {
        return preorderEventService.list();
    }

    @GetMapping("/{id}")
    public PreorderEventResponse get(@PathVariable long id) {
        return preorderEventService.get(id);
    }

    @PostMapping
    public PreorderEventResponse create(@RequestBody PreorderEventRequest request) {
        return preorderEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return preorderEventService.countsByStatus();
    }
}
