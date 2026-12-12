package com.example.catalog.analytics.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsEventEventService {

    private final AnalyticsEventEventRepository analyticsEventEventRepository;

    public AnalyticsEventEventService(AnalyticsEventEventRepository analyticsEventEventRepository) {
        this.analyticsEventEventRepository = analyticsEventEventRepository;
    }

    @Transactional
    public AnalyticsEventEventResponse create(AnalyticsEventEventRequest request) {
        return AnalyticsEventEventResponse.from(analyticsEventEventRepository.save(new AnalyticsEventEvent(request.channel(), request.priority(), request.region(), request.active())));
    }

    @Transactional(readOnly = true)
    public AnalyticsEventEventResponse get(long id) {
        return AnalyticsEventEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AnalyticsEventEventResponse> list() {
        return analyticsEventEventRepository.findAll().stream().map(AnalyticsEventEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<AnalyticsEventEvent> old = analyticsEventEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        analyticsEventEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(162);
    }

    private AnalyticsEventEvent find(long id) {
        return analyticsEventEventRepository.findById(id).orElseThrow(() -> new NotFoundException("AnalyticsEventEvent", id));
    }
}
