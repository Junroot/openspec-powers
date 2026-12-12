package com.example.catalog.preorder;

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
@RequestMapping("/preorders")
public class PreorderController {

    private final PreorderService preorderService;
    private final PreorderMaintenance preorderMaintenance;

    public PreorderController(PreorderService preorderService, PreorderMaintenance preorderMaintenance) {
        this.preorderService = preorderService;
        this.preorderMaintenance = preorderMaintenance;
    }

    @GetMapping
    public List<PreorderResponse> list() {
        return preorderService.list();
    }

    @GetMapping("/{id}")
    public PreorderResponse get(@PathVariable long id) {
        return preorderService.get(id);
    }

    @PostMapping
    public PreorderResponse create(@RequestBody PreorderRequest request) {
        return preorderService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return preorderService.archiveOlderThan(days);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return preorderMaintenance.expireStale(days);
    }
}
