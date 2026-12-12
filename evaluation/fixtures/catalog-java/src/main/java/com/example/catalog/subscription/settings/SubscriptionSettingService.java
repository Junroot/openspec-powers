package com.example.catalog.subscription.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionSettingService {

    private final SubscriptionSettingRepository subscriptionSettingRepository;

    public SubscriptionSettingService(SubscriptionSettingRepository subscriptionSettingRepository) {
        this.subscriptionSettingRepository = subscriptionSettingRepository;
    }

    @Transactional
    public SubscriptionSettingResponse create(SubscriptionSettingRequest request) {
        return SubscriptionSettingResponse.from(subscriptionSettingRepository.save(new SubscriptionSetting(request.title(), request.label(), request.channel(), request.customerId(), request.source())));
    }

    @Transactional(readOnly = true)
    public SubscriptionSettingResponse get(long id) {
        return SubscriptionSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionSettingResponse> list() {
        return subscriptionSettingRepository.findAll().stream().map(SubscriptionSettingResponse::from).toList();
    }

    @Transactional
    public SubscriptionSettingResponse close(long id) {
        SubscriptionSetting value = find(id);
        value.close();
        return SubscriptionSettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionSettingResponse> byStatus(String status) {
        return subscriptionSettingRepository.findByStatus(status).stream().map(SubscriptionSettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(153));
        int closed = 0;
        for (SubscriptionSetting value : subscriptionSettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private SubscriptionSetting find(long id) {
        return subscriptionSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("SubscriptionSetting", id));
    }
}
