package com.example.catalog.subscription;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional
    public SubscriptionResponse create(SubscriptionRequest request) {
        return SubscriptionResponse.from(subscriptionRepository.save(new Subscription(request.rating(), request.priority(), request.reason(), request.reference())));
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse get(long id) {
        return SubscriptionResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> list() {
        return subscriptionRepository.findAll().stream().map(SubscriptionResponse::from).toList();
    }

    @Transactional
    public SubscriptionResponse close(long id) {
        Subscription value = find(id);
        value.close();
        return SubscriptionResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> byStatus(String status) {
        return subscriptionRepository.findByStatus(status).stream().map(SubscriptionResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(167));
        int closed = 0;
        for (Subscription value : subscriptionRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private Subscription find(long id) {
        return subscriptionRepository.findById(id).orElseThrow(() -> new NotFoundException("Subscription", id));
    }
}
