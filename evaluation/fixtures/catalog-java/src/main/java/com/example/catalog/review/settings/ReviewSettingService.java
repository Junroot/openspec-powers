package com.example.catalog.review.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewSettingService {

    private final ReviewSettingRepository reviewSettingRepository;

    public ReviewSettingService(ReviewSettingRepository reviewSettingRepository) {
        this.reviewSettingRepository = reviewSettingRepository;
    }

    @Transactional
    public ReviewSettingResponse create(ReviewSettingRequest request) {
        return ReviewSettingResponse.from(reviewSettingRepository.save(new ReviewSetting(request.rating(), request.quantity(), request.amountCents(), request.locale())));
    }

    @Transactional(readOnly = true)
    public ReviewSettingResponse get(long id) {
        return ReviewSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReviewSettingResponse> list() {
        return reviewSettingRepository.findAll().stream().map(ReviewSettingResponse::from).toList();
    }

    @Transactional
    public ReviewSettingResponse close(long id) {
        ReviewSetting value = find(id);
        value.close();
        return ReviewSettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<ReviewSettingResponse> byStatus(String status) {
        return reviewSettingRepository.findByStatus(status).stream().map(ReviewSettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(83));
        int closed = 0;
        for (ReviewSetting value : reviewSettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private ReviewSetting find(long id) {
        return reviewSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("ReviewSetting", id));
    }
}
