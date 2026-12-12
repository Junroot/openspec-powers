package com.example.catalog.audit.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditEntrySettingService {

    private final AuditEntrySettingRepository auditEntrySettingRepository;

    public AuditEntrySettingService(AuditEntrySettingRepository auditEntrySettingRepository) {
        this.auditEntrySettingRepository = auditEntrySettingRepository;
    }

    @Transactional
    public AuditEntrySettingResponse create(AuditEntrySettingRequest request) {
        return AuditEntrySettingResponse.from(auditEntrySettingRepository.save(new AuditEntrySetting(request.rating(), request.region(), request.reason(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public AuditEntrySettingResponse get(long id) {
        return AuditEntrySettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AuditEntrySettingResponse> list() {
        return auditEntrySettingRepository.findAll().stream().map(AuditEntrySettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditEntrySettingResponse> recent(int limit) {
        return auditEntrySettingRepository.findAll().stream()
                .sorted(Comparator.comparing(AuditEntrySetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(AuditEntrySettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(159));
        return (int) auditEntrySettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private AuditEntrySetting find(long id) {
        return auditEntrySettingRepository.findById(id).orElseThrow(() -> new NotFoundException("AuditEntrySetting", id));
    }
}
