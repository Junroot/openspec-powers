package com.example.catalog.fraud.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraudCheckSettingService {

    private final FraudCheckSettingRepository fraudCheckSettingRepository;

    public FraudCheckSettingService(FraudCheckSettingRepository fraudCheckSettingRepository) {
        this.fraudCheckSettingRepository = fraudCheckSettingRepository;
    }

    @Transactional
    public FraudCheckSettingResponse create(FraudCheckSettingRequest request) {
        return FraudCheckSettingResponse.from(fraudCheckSettingRepository.save(new FraudCheckSetting(request.title(), request.points(), request.label(), request.region(), request.reason())));
    }

    @Transactional(readOnly = true)
    public FraudCheckSettingResponse get(long id) {
        return FraudCheckSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FraudCheckSettingResponse> list() {
        return fraudCheckSettingRepository.findAll().stream().map(FraudCheckSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FraudCheckSettingResponse> recent(int limit) {
        return fraudCheckSettingRepository.findAll().stream()
                .sorted(Comparator.comparing(FraudCheckSetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(FraudCheckSettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(27));
        return (int) fraudCheckSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private FraudCheckSetting find(long id) {
        return fraudCheckSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("FraudCheckSetting", id));
    }
}
