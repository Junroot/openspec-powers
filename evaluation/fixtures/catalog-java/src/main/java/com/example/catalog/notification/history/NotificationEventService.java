package com.example.catalog.notification.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationEventService {

    private final NotificationEventRepository notificationEventRepository;

    public NotificationEventService(NotificationEventRepository notificationEventRepository) {
        this.notificationEventRepository = notificationEventRepository;
    }

    @Transactional
    public NotificationEventResponse create(NotificationEventRequest request) {
        return NotificationEventResponse.from(notificationEventRepository.save(new NotificationEvent(request.channel(), request.reason(), request.amountCents(), request.source())));
    }

    @Transactional(readOnly = true)
    public NotificationEventResponse get(long id) {
        return NotificationEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<NotificationEventResponse> list() {
        return notificationEventRepository.findAll().stream().map(NotificationEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<NotificationEvent> old = notificationEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        notificationEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(175);
    }

    private NotificationEvent find(long id) {
        return notificationEventRepository.findById(id).orElseThrow(() -> new NotFoundException("NotificationEvent", id));
    }
}
