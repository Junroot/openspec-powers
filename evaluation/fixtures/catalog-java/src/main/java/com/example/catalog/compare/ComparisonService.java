package com.example.catalog.compare;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComparisonService {

    private final ComparisonRepository comparisonRepository;

    public ComparisonService(ComparisonRepository comparisonRepository) {
        this.comparisonRepository = comparisonRepository;
    }

    @Transactional
    public ComparisonResponse create(ComparisonRequest request) {
        return ComparisonResponse.from(comparisonRepository.save(new Comparison(request.rating(), request.reason(), request.active(), request.locale())));
    }

    @Transactional(readOnly = true)
    public ComparisonResponse get(long id) {
        return ComparisonResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ComparisonResponse> list() {
        return comparisonRepository.findAll().stream().map(ComparisonResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ComparisonResponse> recent(int limit) {
        return comparisonRepository.findAll().stream()
                .sorted(Comparator.comparing(Comparison::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(ComparisonResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(116));
        return (int) comparisonRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private Comparison find(long id) {
        return comparisonRepository.findById(id).orElseThrow(() -> new NotFoundException("Comparison", id));
    }
}
