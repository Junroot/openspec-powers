package com.example.catalog.fraud;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraudCheckService {

    private final FraudCheckRepository fraudCheckRepository;

    public FraudCheckService(FraudCheckRepository fraudCheckRepository) {
        this.fraudCheckRepository = fraudCheckRepository;
    }

    @Transactional
    public FraudCheckResponse create(FraudCheckRequest request) {
        return FraudCheckResponse.from(fraudCheckRepository.save(new FraudCheck(request.channel(), request.region(), request.locale(), request.source())));
    }

    @Transactional(readOnly = true)
    public FraudCheckResponse get(long id) {
        return FraudCheckResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FraudCheckResponse> list() {
        return fraudCheckRepository.findAll().stream().map(FraudCheckResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FraudCheckResponse> recent(int limit) {
        return fraudCheckRepository.findAll().stream()
                .sorted(Comparator.comparing(FraudCheck::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(FraudCheckResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(60));
        return (int) fraudCheckRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private FraudCheck find(long id) {
        return fraudCheckRepository.findById(id).orElseThrow(() -> new NotFoundException("FraudCheck", id));
    }
}
