package com.example.catalog.question.history;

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
@RequestMapping("/questions/history")
public class ProductQuestionEventController {

    private final ProductQuestionEventService productQuestionEventService;
    private final ProductQuestionEventMaintenance productQuestionEventMaintenance;

    public ProductQuestionEventController(ProductQuestionEventService productQuestionEventService, ProductQuestionEventMaintenance productQuestionEventMaintenance) {
        this.productQuestionEventService = productQuestionEventService;
        this.productQuestionEventMaintenance = productQuestionEventMaintenance;
    }

    @GetMapping
    public List<ProductQuestionEventResponse> list() {
        return productQuestionEventService.list();
    }

    @GetMapping("/{id}")
    public ProductQuestionEventResponse get(@PathVariable long id) {
        return productQuestionEventService.get(id);
    }

    @PostMapping
    public ProductQuestionEventResponse create(@RequestBody ProductQuestionEventRequest request) {
        return productQuestionEventService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return productQuestionEventService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public ProductQuestionEventItemView item(@PathVariable long id) {
        return productQuestionEventService.itemView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return productQuestionEventMaintenance.expireStale(days);
    }
}
