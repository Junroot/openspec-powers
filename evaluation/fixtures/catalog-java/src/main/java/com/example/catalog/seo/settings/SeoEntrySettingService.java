package com.example.catalog.seo.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeoEntrySettingService {

    private final SeoEntrySettingRepository seoEntrySettingRepository;

    public SeoEntrySettingService(SeoEntrySettingRepository seoEntrySettingRepository) {
        this.seoEntrySettingRepository = seoEntrySettingRepository;
    }

    @Transactional
    public SeoEntrySettingResponse create(SeoEntrySettingRequest request) {
        return SeoEntrySettingResponse.from(seoEntrySettingRepository.save(new SeoEntrySetting(request.region(), request.amountCents(), request.active())));
    }

    @Transactional(readOnly = true)
    public SeoEntrySettingResponse get(long id) {
        return SeoEntrySettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SeoEntrySettingResponse> list() {
        return seoEntrySettingRepository.findAll().stream().map(SeoEntrySettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<SeoEntrySetting> old = seoEntrySettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        seoEntrySettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(123);
    }

    private SeoEntrySetting find(long id) {
        return seoEntrySettingRepository.findById(id).orElseThrow(() -> new NotFoundException("SeoEntrySetting", id));
    }
}
