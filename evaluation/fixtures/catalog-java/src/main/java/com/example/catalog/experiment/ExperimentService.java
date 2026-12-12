package com.example.catalog.experiment;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExperimentService {

    private final ExperimentRepository experimentRepository;

    public ExperimentService(ExperimentRepository experimentRepository) {
        this.experimentRepository = experimentRepository;
    }

    @Transactional
    public ExperimentResponse create(ExperimentRequest request) {
        return ExperimentResponse.from(experimentRepository.save(new Experiment(request.points(), request.channel(), request.active())));
    }

    @Transactional(readOnly = true)
    public ExperimentResponse get(long id) {
        return ExperimentResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ExperimentResponse> list() {
        return experimentRepository.findAll().stream().map(ExperimentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ExperimentResponse> recent(int limit) {
        return experimentRepository.findAll().stream()
                .sorted(Comparator.comparing(Experiment::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(ExperimentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(165));
        return (int) experimentRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private Experiment find(long id) {
        return experimentRepository.findById(id).orElseThrow(() -> new NotFoundException("Experiment", id));
    }
}
