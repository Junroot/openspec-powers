package com.example.catalog.rating;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RatingSummaryService {

    private final RatingSummaryRepository ratingSummaryRepository;

    public RatingSummaryService(RatingSummaryRepository ratingSummaryRepository) {
        this.ratingSummaryRepository = ratingSummaryRepository;
    }

    @Transactional
    public RatingSummaryResponse create(RatingSummaryRequest request) {
        return RatingSummaryResponse.from(ratingSummaryRepository.save(new RatingSummary(request.customerId(), request.locale(), request.source())));
    }

    @Transactional(readOnly = true)
    public RatingSummaryResponse get(long id) {
        return RatingSummaryResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<RatingSummaryResponse> list() {
        return ratingSummaryRepository.findAll().stream().map(RatingSummaryResponse::from).toList();
    }

    @Transactional
    public RatingSummaryResponse close(long id) {
        RatingSummary value = find(id);
        value.close();
        return RatingSummaryResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<RatingSummaryResponse> byStatus(String status) {
        return ratingSummaryRepository.findByStatus(status).stream().map(RatingSummaryResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(141));
        int closed = 0;
        for (RatingSummary value : ratingSummaryRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private RatingSummary find(long id) {
        return ratingSummaryRepository.findById(id).orElseThrow(() -> new NotFoundException("RatingSummary", id));
    }
}
