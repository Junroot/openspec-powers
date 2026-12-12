package com.example.catalog.returns.settings;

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
@RequestMapping("/returns/settings")
public class ReturnRequestSettingController {

    private final ReturnRequestSettingService returnRequestSettingService;
    private final ReturnRequestSettingMaintenance returnRequestSettingMaintenance;

    public ReturnRequestSettingController(ReturnRequestSettingService returnRequestSettingService, ReturnRequestSettingMaintenance returnRequestSettingMaintenance) {
        this.returnRequestSettingService = returnRequestSettingService;
        this.returnRequestSettingMaintenance = returnRequestSettingMaintenance;
    }

    @GetMapping
    public List<ReturnRequestSettingResponse> list() {
        return returnRequestSettingService.list();
    }

    @GetMapping("/{id}")
    public ReturnRequestSettingResponse get(@PathVariable long id) {
        return returnRequestSettingService.get(id);
    }

    @PostMapping
    public ReturnRequestSettingResponse create(@RequestBody ReturnRequestSettingRequest request) {
        return returnRequestSettingService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return returnRequestSettingService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public ReturnRequestSettingItemView item(@PathVariable long id) {
        return returnRequestSettingService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public ReturnRequestSettingPriceView price(@PathVariable long id) {
        return returnRequestSettingService.priceView(id);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return returnRequestSettingMaintenance.expireStale(days);
    }
}
