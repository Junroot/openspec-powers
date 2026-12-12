package com.example.catalog.returns;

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
@RequestMapping("/returns")
public class ReturnRequestController {

    private final ReturnRequestService returnRequestService;

    public ReturnRequestController(ReturnRequestService returnRequestService) {
        this.returnRequestService = returnRequestService;
    }

    @GetMapping
    public List<ReturnRequestResponse> list() {
        return returnRequestService.list();
    }

    @GetMapping("/{id}")
    public ReturnRequestResponse get(@PathVariable long id) {
        return returnRequestService.get(id);
    }

    @PostMapping
    public ReturnRequestResponse create(@RequestBody ReturnRequestRequest request) {
        return returnRequestService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return returnRequestService.archiveOlderThan(days);
    }

    @GetMapping("/badges/{categoryId}")
    public ReturnRequestBadge badge(@PathVariable long categoryId) {
        return returnRequestService.badge(categoryId);
    }
}
