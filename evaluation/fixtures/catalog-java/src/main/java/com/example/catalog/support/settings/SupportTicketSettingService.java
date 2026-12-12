package com.example.catalog.support.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupportTicketSettingService {

    private final SupportTicketSettingRepository supportTicketSettingRepository;

    public SupportTicketSettingService(SupportTicketSettingRepository supportTicketSettingRepository) {
        this.supportTicketSettingRepository = supportTicketSettingRepository;
    }

    @Transactional
    public SupportTicketSettingResponse create(SupportTicketSettingRequest request) {
        return SupportTicketSettingResponse.from(supportTicketSettingRepository.save(new SupportTicketSetting(request.rating(), request.quantity(), request.channel(), request.priority(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public SupportTicketSettingResponse get(long id) {
        return SupportTicketSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SupportTicketSettingResponse> list() {
        return supportTicketSettingRepository.findAll().stream().map(SupportTicketSettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<SupportTicketSetting> old = supportTicketSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        supportTicketSettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(14);
    }

    private SupportTicketSetting find(long id) {
        return supportTicketSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("SupportTicketSetting", id));
    }
}
