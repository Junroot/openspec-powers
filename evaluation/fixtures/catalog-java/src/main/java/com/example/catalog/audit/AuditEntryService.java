package com.example.catalog.audit;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditEntryService {

    private final AuditEntryRepository auditEntryRepository;

    public AuditEntryService(AuditEntryRepository auditEntryRepository) {
        this.auditEntryRepository = auditEntryRepository;
    }

    @Transactional
    public AuditEntryResponse create(AuditEntryRequest request) {
        return AuditEntryResponse.from(auditEntryRepository.save(new AuditEntry(request.region(), request.customerId(), request.source())));
    }

    @Transactional(readOnly = true)
    public AuditEntryResponse get(long id) {
        return AuditEntryResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AuditEntryResponse> list() {
        return auditEntryRepository.findAll().stream().map(AuditEntryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditEntryResponse> recent(int limit) {
        return auditEntryRepository.findAll().stream()
                .sorted(Comparator.comparing(AuditEntry::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(AuditEntryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(102));
        return (int) auditEntryRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private AuditEntry find(long id) {
        return auditEntryRepository.findById(id).orElseThrow(() -> new NotFoundException("AuditEntry", id));
    }
}
