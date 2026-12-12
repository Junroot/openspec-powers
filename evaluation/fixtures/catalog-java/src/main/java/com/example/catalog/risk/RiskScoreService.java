package com.example.catalog.risk;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RiskScoreService {

    private final RiskScoreRepository riskScoreRepository;

    public RiskScoreService(RiskScoreRepository riskScoreRepository) {
        this.riskScoreRepository = riskScoreRepository;
    }

    @Transactional
    public RiskScoreResponse create(RiskScoreRequest request) {
        return RiskScoreResponse.from(riskScoreRepository.save(new RiskScore(request.title(), request.quantity(), request.reason(), request.attempts(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public RiskScoreResponse get(long id) {
        return RiskScoreResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<RiskScoreResponse> list() {
        return riskScoreRepository.findAll().stream().map(RiskScoreResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<RiskScore> old = riskScoreRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        riskScoreRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(76);
    }

    private RiskScore find(long id) {
        return riskScoreRepository.findById(id).orElseThrow(() -> new NotFoundException("RiskScore", id));
    }
}
