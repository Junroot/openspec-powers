package com.example.catalog.fraud.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraudCheckEventService {

    private final FraudCheckEventRepository fraudCheckEventRepository;

    public FraudCheckEventService(FraudCheckEventRepository fraudCheckEventRepository) {
        this.fraudCheckEventRepository = fraudCheckEventRepository;
    }

    @Transactional
    public FraudCheckEventResponse create(FraudCheckEventRequest request) {
        return FraudCheckEventResponse.from(fraudCheckEventRepository.save(new FraudCheckEvent(request.title(), request.note(), request.active())));
    }

    @Transactional(readOnly = true)
    public FraudCheckEventResponse get(long id) {
        return FraudCheckEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FraudCheckEventResponse> list() {
        return fraudCheckEventRepository.findAll().stream().map(FraudCheckEventResponse::from).toList();
    }

    @Transactional
    public FraudCheckEventResponse close(long id) {
        FraudCheckEvent value = find(id);
        value.close();
        return FraudCheckEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<FraudCheckEventResponse> byStatus(String status) {
        return fraudCheckEventRepository.findByStatus(status).stream().map(FraudCheckEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(55));
        int closed = 0;
        for (FraudCheckEvent value : fraudCheckEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private FraudCheckEvent find(long id) {
        return fraudCheckEventRepository.findById(id).orElseThrow(() -> new NotFoundException("FraudCheckEvent", id));
    }
}
