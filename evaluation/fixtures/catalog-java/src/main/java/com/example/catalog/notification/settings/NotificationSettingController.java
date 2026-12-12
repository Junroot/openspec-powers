package com.example.catalog.notification.settings;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications/settings")
public class NotificationSettingController {

    private final NotificationSettingService notificationSettingService;

    public NotificationSettingController(NotificationSettingService notificationSettingService) {
        this.notificationSettingService = notificationSettingService;
    }

    @GetMapping
    public List<NotificationSettingResponse> list() {
        return notificationSettingService.list();
    }

    @GetMapping("/{id}")
    public NotificationSettingResponse get(@PathVariable long id) {
        return notificationSettingService.get(id);
    }

    @PostMapping
    public NotificationSettingResponse create(@RequestBody NotificationSettingRequest request) {
        return notificationSettingService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return notificationSettingService.countsByStatus();
    }
}
