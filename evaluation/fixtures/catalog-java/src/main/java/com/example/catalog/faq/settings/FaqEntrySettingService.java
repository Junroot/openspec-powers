package com.example.catalog.faq.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FaqEntrySettingService {

    private final FaqEntrySettingRepository faqEntrySettingRepository;

    public FaqEntrySettingService(FaqEntrySettingRepository faqEntrySettingRepository) {
        this.faqEntrySettingRepository = faqEntrySettingRepository;
    }

    @Transactional
    public FaqEntrySettingResponse create(FaqEntrySettingRequest request) {
        return FaqEntrySettingResponse.from(faqEntrySettingRepository.save(new FaqEntrySetting(request.priority(), request.region(), request.locale())));
    }

    @Transactional(readOnly = true)
    public FaqEntrySettingResponse get(long id) {
        return FaqEntrySettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FaqEntrySettingResponse> list() {
        return faqEntrySettingRepository.findAll().stream().map(FaqEntrySettingResponse::from).toList();
    }

    @Transactional
    public FaqEntrySettingResponse close(long id) {
        FaqEntrySetting value = find(id);
        value.close();
        return FaqEntrySettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<FaqEntrySettingResponse> byStatus(String status) {
        return faqEntrySettingRepository.findByStatus(status).stream().map(FaqEntrySettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(104));
        int closed = 0;
        for (FaqEntrySetting value : faqEntrySettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private FaqEntrySetting find(long id) {
        return faqEntrySettingRepository.findById(id).orElseThrow(() -> new NotFoundException("FaqEntrySetting", id));
    }
}
