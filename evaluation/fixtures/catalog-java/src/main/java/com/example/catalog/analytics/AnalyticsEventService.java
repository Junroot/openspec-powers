package com.example.catalog.analytics;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsEventService {

    private final AnalyticsEventRepository analyticsEventRepository;

    public AnalyticsEventService(AnalyticsEventRepository analyticsEventRepository) {
        this.analyticsEventRepository = analyticsEventRepository;
    }

    @Transactional
    public AnalyticsEventResponse create(AnalyticsEventRequest request) {
        return AnalyticsEventResponse.from(analyticsEventRepository.save(new AnalyticsEvent(request.quantity(), request.reason(), request.reference(), request.attempts(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public AnalyticsEventResponse get(long id) {
        return AnalyticsEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AnalyticsEventResponse> list() {
        return analyticsEventRepository.findAll().stream().map(AnalyticsEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return analyticsEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(AnalyticsEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) analyticsEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public AnalyticsEventResponse recordEvent(String payload) {
        return AnalyticsEventResponse.from(analyticsEventRepository.save(AnalyticsEvent.fromEvent(payload)));
    }

    private AnalyticsEvent find(long id) {
        return analyticsEventRepository.findById(id).orElseThrow(() -> new NotFoundException("AnalyticsEvent", id));
    }
}
