package com.example.catalog.rating.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RatingSummaryEventService {

    private final RatingSummaryEventRepository ratingSummaryEventRepository;

    public RatingSummaryEventService(RatingSummaryEventRepository ratingSummaryEventRepository) {
        this.ratingSummaryEventRepository = ratingSummaryEventRepository;
    }

    @Transactional
    public RatingSummaryEventResponse create(RatingSummaryEventRequest request) {
        return RatingSummaryEventResponse.from(ratingSummaryEventRepository.save(new RatingSummaryEvent(request.note(), request.rating(), request.quantity(), request.customerId(), request.active())));
    }

    @Transactional(readOnly = true)
    public RatingSummaryEventResponse get(long id) {
        return RatingSummaryEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<RatingSummaryEventResponse> list() {
        return ratingSummaryEventRepository.findAll().stream().map(RatingSummaryEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RatingSummaryEventResponse> recent(int limit) {
        return ratingSummaryEventRepository.findAll().stream()
                .sorted(Comparator.comparing(RatingSummaryEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(RatingSummaryEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(91));
        return (int) ratingSummaryEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private RatingSummaryEvent find(long id) {
        return ratingSummaryEventRepository.findById(id).orElseThrow(() -> new NotFoundException("RatingSummaryEvent", id));
    }
}
