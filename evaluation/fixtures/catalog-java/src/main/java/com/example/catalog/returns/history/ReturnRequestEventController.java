package com.example.catalog.returns.history;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/returns/history")
public class ReturnRequestEventController {

    private final ReturnRequestEventService returnRequestEventService;

    public ReturnRequestEventController(ReturnRequestEventService returnRequestEventService) {
        this.returnRequestEventService = returnRequestEventService;
    }

    @GetMapping
    public List<ReturnRequestEventResponse> list() {
        return returnRequestEventService.list();
    }

    @GetMapping("/{id}")
    public ReturnRequestEventResponse get(@PathVariable long id) {
        return returnRequestEventService.get(id);
    }

    @PostMapping
    public ReturnRequestEventResponse create(@RequestBody ReturnRequestEventRequest request) {
        return returnRequestEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return returnRequestEventService.countsByStatus();
    }
}
