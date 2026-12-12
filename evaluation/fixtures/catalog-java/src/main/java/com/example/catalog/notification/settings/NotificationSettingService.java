package com.example.catalog.notification.settings;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationSettingService {

    private final NotificationSettingRepository notificationSettingRepository;

    public NotificationSettingService(NotificationSettingRepository notificationSettingRepository) {
        this.notificationSettingRepository = notificationSettingRepository;
    }

    @Transactional
    public NotificationSettingResponse create(NotificationSettingRequest request) {
        return NotificationSettingResponse.from(notificationSettingRepository.save(new NotificationSetting(request.points(), request.reason(), request.amountCents())));
    }

    @Transactional(readOnly = true)
    public NotificationSettingResponse get(long id) {
        return NotificationSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<NotificationSettingResponse> list() {
        return notificationSettingRepository.findAll().stream().map(NotificationSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return notificationSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(NotificationSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) notificationSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public NotificationSettingResponse recordEvent(String payload) {
        return NotificationSettingResponse.from(notificationSettingRepository.save(NotificationSetting.fromEvent(payload)));
    }

    private NotificationSetting find(long id) {
        return notificationSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("NotificationSetting", id));
    }
}
