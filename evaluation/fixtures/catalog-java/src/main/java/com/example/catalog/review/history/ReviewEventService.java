package com.example.catalog.review.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewEventService {

    private final ReviewEventRepository reviewEventRepository;

    public ReviewEventService(ReviewEventRepository reviewEventRepository) {
        this.reviewEventRepository = reviewEventRepository;
    }

    @Transactional
    public ReviewEventResponse create(ReviewEventRequest request) {
        return ReviewEventResponse.from(reviewEventRepository.save(new ReviewEvent(request.rating(), request.channel(), request.amountCents(), request.customerId(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public ReviewEventResponse get(long id) {
        return ReviewEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReviewEventResponse> list() {
        return reviewEventRepository.findAll().stream().map(ReviewEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewEventResponse> recent(int limit) {
        return reviewEventRepository.findAll().stream()
                .sorted(Comparator.comparing(ReviewEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(ReviewEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(25));
        return (int) reviewEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private ReviewEvent find(long id) {
        return reviewEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ReviewEvent", id));
    }
}
