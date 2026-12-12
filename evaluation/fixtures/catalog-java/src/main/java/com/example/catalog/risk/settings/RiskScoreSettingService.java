package com.example.catalog.risk.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RiskScoreSettingService {

    private final RiskScoreSettingRepository riskScoreSettingRepository;

    public RiskScoreSettingService(RiskScoreSettingRepository riskScoreSettingRepository) {
        this.riskScoreSettingRepository = riskScoreSettingRepository;
    }

    @Transactional
    public RiskScoreSettingResponse create(RiskScoreSettingRequest request) {
        return RiskScoreSettingResponse.from(riskScoreSettingRepository.save(new RiskScoreSetting(request.title(), request.channel(), request.reference())));
    }

    @Transactional(readOnly = true)
    public RiskScoreSettingResponse get(long id) {
        return RiskScoreSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<RiskScoreSettingResponse> list() {
        return riskScoreSettingRepository.findAll().stream().map(RiskScoreSettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<RiskScoreSetting> old = riskScoreSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        riskScoreSettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(67);
    }

    private RiskScoreSetting find(long id) {
        return riskScoreSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("RiskScoreSetting", id));
    }
}
