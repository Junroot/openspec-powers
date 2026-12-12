package com.example.catalog.notification.history;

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
@RequestMapping("/notifications/history")
public class NotificationEventController {

    private final NotificationEventService notificationEventService;
    private final NotificationEventMaintenance notificationEventMaintenance;

    public NotificationEventController(NotificationEventService notificationEventService, NotificationEventMaintenance notificationEventMaintenance) {
        this.notificationEventService = notificationEventService;
        this.notificationEventMaintenance = notificationEventMaintenance;
    }

    @GetMapping
    public List<NotificationEventResponse> list() {
        return notificationEventService.list();
    }

    @GetMapping("/{id}")
    public NotificationEventResponse get(@PathVariable long id) {
        return notificationEventService.get(id);
    }

    @PostMapping
    public NotificationEventResponse create(@RequestBody NotificationEventRequest request) {
        return notificationEventService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return notificationEventService.archiveOlderThan(days);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return notificationEventMaintenance.expireStale(days);
    }
}
