package com.example.catalog.review;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional
    public ReviewResponse create(ReviewRequest request) {
        return ReviewResponse.from(reviewRepository.save(new Review(request.note(), request.priority(), request.reason())));
    }

    @Transactional(readOnly = true)
    public ReviewResponse get(long id) {
        return ReviewResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> list() {
        return reviewRepository.findAll().stream().map(ReviewResponse::from).toList();
    }

    @Transactional
    public ReviewResponse close(long id) {
        Review value = find(id);
        value.close();
        return ReviewResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> byStatus(String status) {
        return reviewRepository.findByStatus(status).stream().map(ReviewResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(75));
        int closed = 0;
        for (Review value : reviewRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private Review find(long id) {
        return reviewRepository.findById(id).orElseThrow(() -> new NotFoundException("Review", id));
    }
}
