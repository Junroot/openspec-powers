package com.example.catalog.risk.history;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RiskScoreEventService {

    private final RiskScoreEventRepository riskScoreEventRepository;

    public RiskScoreEventService(RiskScoreEventRepository riskScoreEventRepository) {
        this.riskScoreEventRepository = riskScoreEventRepository;
    }

    @Transactional
    public RiskScoreEventResponse create(RiskScoreEventRequest request) {
        return RiskScoreEventResponse.from(riskScoreEventRepository.save(new RiskScoreEvent(request.points(), request.quantity(), request.label(), request.active())));
    }

    @Transactional(readOnly = true)
    public RiskScoreEventResponse get(long id) {
        return RiskScoreEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<RiskScoreEventResponse> list() {
        return riskScoreEventRepository.findAll().stream().map(RiskScoreEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return riskScoreEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(RiskScoreEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) riskScoreEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public RiskScoreEventResponse recordEvent(String payload) {
        return RiskScoreEventResponse.from(riskScoreEventRepository.save(RiskScoreEvent.fromEvent(payload)));
    }

    private RiskScoreEvent find(long id) {
        return riskScoreEventRepository.findById(id).orElseThrow(() -> new NotFoundException("RiskScoreEvent", id));
    }
}
