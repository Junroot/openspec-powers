package com.example.catalog.experiment.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExperimentSettingService {

    private final ExperimentSettingRepository experimentSettingRepository;

    public ExperimentSettingService(ExperimentSettingRepository experimentSettingRepository) {
        this.experimentSettingRepository = experimentSettingRepository;
    }

    @Transactional
    public ExperimentSettingResponse create(ExperimentSettingRequest request) {
        return ExperimentSettingResponse.from(experimentSettingRepository.save(new ExperimentSetting(request.points(), request.priority(), request.reason(), request.active())));
    }

    @Transactional(readOnly = true)
    public ExperimentSettingResponse get(long id) {
        return ExperimentSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ExperimentSettingResponse> list() {
        return experimentSettingRepository.findAll().stream().map(ExperimentSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ExperimentSettingResponse> recent(int limit) {
        return experimentSettingRepository.findAll().stream()
                .sorted(Comparator.comparing(ExperimentSetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(ExperimentSettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(157));
        return (int) experimentSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private ExperimentSetting find(long id) {
        return experimentSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("ExperimentSetting", id));
    }
}
