package com.example.catalog.compliance;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComplianceCaseService {

    private final ComplianceCaseRepository complianceCaseRepository;

    public ComplianceCaseService(ComplianceCaseRepository complianceCaseRepository) {
        this.complianceCaseRepository = complianceCaseRepository;
    }

    @Transactional
    public ComplianceCaseResponse create(ComplianceCaseRequest request) {
        return ComplianceCaseResponse.from(complianceCaseRepository.save(new ComplianceCase(request.points(), request.channel(), request.amountCents())));
    }

    @Transactional(readOnly = true)
    public ComplianceCaseResponse get(long id) {
        return ComplianceCaseResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ComplianceCaseResponse> list() {
        return complianceCaseRepository.findAll().stream().map(ComplianceCaseResponse::from).toList();
    }

    @Transactional
    public ComplianceCaseResponse close(long id) {
        ComplianceCase value = find(id);
        value.close();
        return ComplianceCaseResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<ComplianceCaseResponse> byStatus(String status) {
        return complianceCaseRepository.findByStatus(status).stream().map(ComplianceCaseResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(164));
        int closed = 0;
        for (ComplianceCase value : complianceCaseRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private ComplianceCase find(long id) {
        return complianceCaseRepository.findById(id).orElseThrow(() -> new NotFoundException("ComplianceCase", id));
    }
}
