package com.example.catalog.audit.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditEntryEventService {

    private final AuditEntryEventRepository auditEntryEventRepository;

    public AuditEntryEventService(AuditEntryEventRepository auditEntryEventRepository) {
        this.auditEntryEventRepository = auditEntryEventRepository;
    }

    @Transactional
    public AuditEntryEventResponse create(AuditEntryEventRequest request) {
        return AuditEntryEventResponse.from(auditEntryEventRepository.save(new AuditEntryEvent(request.title(), request.quantity(), request.reason(), request.reference(), request.source())));
    }

    @Transactional(readOnly = true)
    public AuditEntryEventResponse get(long id) {
        return AuditEntryEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AuditEntryEventResponse> list() {
        return auditEntryEventRepository.findAll().stream().map(AuditEntryEventResponse::from).toList();
    }

    @Transactional
    public AuditEntryEventResponse close(long id) {
        AuditEntryEvent value = find(id);
        value.close();
        return AuditEntryEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<AuditEntryEventResponse> byStatus(String status) {
        return auditEntryEventRepository.findByStatus(status).stream().map(AuditEntryEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(110));
        int closed = 0;
        for (AuditEntryEvent value : auditEntryEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private AuditEntryEvent find(long id) {
        return auditEntryEventRepository.findById(id).orElseThrow(() -> new NotFoundException("AuditEntryEvent", id));
    }
}
