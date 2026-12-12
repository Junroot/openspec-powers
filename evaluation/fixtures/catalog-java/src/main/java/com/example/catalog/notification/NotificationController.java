package com.example.catalog.notification;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> list() {
        return notificationService.list();
    }

    @GetMapping("/{id}")
    public NotificationResponse get(@PathVariable long id) {
        return notificationService.get(id);
    }

    @PostMapping
    public NotificationResponse create(@RequestBody NotificationRequest request) {
        return notificationService.create(request);
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return notificationService.countsByStatus();
    }

    @GetMapping("/{id}/item")
    public NotificationItemView item(@PathVariable long id) {
        return notificationService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public NotificationPriceView price(@PathVariable long id) {
        return notificationService.priceView(id);
    }
}
