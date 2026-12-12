package com.example.catalog.compliance.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComplianceCaseEventService {

    private final ComplianceCaseEventRepository complianceCaseEventRepository;

    public ComplianceCaseEventService(ComplianceCaseEventRepository complianceCaseEventRepository) {
        this.complianceCaseEventRepository = complianceCaseEventRepository;
    }

    @Transactional
    public ComplianceCaseEventResponse create(ComplianceCaseEventRequest request) {
        return ComplianceCaseEventResponse.from(complianceCaseEventRepository.save(new ComplianceCaseEvent(request.rating(), request.channel(), request.region(), request.amountCents(), request.locale())));
    }

    @Transactional(readOnly = true)
    public ComplianceCaseEventResponse get(long id) {
        return ComplianceCaseEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ComplianceCaseEventResponse> list() {
        return complianceCaseEventRepository.findAll().stream().map(ComplianceCaseEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ComplianceCaseEventResponse> recent(int limit) {
        return complianceCaseEventRepository.findAll().stream()
                .sorted(Comparator.comparing(ComplianceCaseEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(ComplianceCaseEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(142));
        return (int) complianceCaseEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private ComplianceCaseEvent find(long id) {
        return complianceCaseEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ComplianceCaseEvent", id));
    }
}
