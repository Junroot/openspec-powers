package com.example.catalog.featureflag.history;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeatureFlagEventService {

    private final FeatureFlagEventRepository featureFlagEventRepository;

    public FeatureFlagEventService(FeatureFlagEventRepository featureFlagEventRepository) {
        this.featureFlagEventRepository = featureFlagEventRepository;
    }

    @Transactional
    public FeatureFlagEventResponse create(FeatureFlagEventRequest request) {
        return FeatureFlagEventResponse.from(featureFlagEventRepository.save(new FeatureFlagEvent(request.title(), request.channel(), request.locale())));
    }

    @Transactional(readOnly = true)
    public FeatureFlagEventResponse get(long id) {
        return FeatureFlagEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FeatureFlagEventResponse> list() {
        return featureFlagEventRepository.findAll().stream().map(FeatureFlagEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return featureFlagEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(FeatureFlagEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) featureFlagEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public FeatureFlagEventResponse recordEvent(String payload) {
        return FeatureFlagEventResponse.from(featureFlagEventRepository.save(FeatureFlagEvent.fromEvent(payload)));
    }

    private FeatureFlagEvent find(long id) {
        return featureFlagEventRepository.findById(id).orElseThrow(() -> new NotFoundException("FeatureFlagEvent", id));
    }
}
