package com.example.catalog.seo;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeoEntryService {

    private final SeoEntryRepository seoEntryRepository;

    public SeoEntryService(SeoEntryRepository seoEntryRepository) {
        this.seoEntryRepository = seoEntryRepository;
    }

    @Transactional
    public SeoEntryResponse create(SeoEntryRequest request) {
        return SeoEntryResponse.from(seoEntryRepository.save(new SeoEntry(request.title(), request.label(), request.channel(), request.amountCents(), request.customerId())));
    }

    @Transactional(readOnly = true)
    public SeoEntryResponse get(long id) {
        return SeoEntryResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SeoEntryResponse> list() {
        return seoEntryRepository.findAll().stream().map(SeoEntryResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<SeoEntry> old = seoEntryRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        seoEntryRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(152);
    }

    private SeoEntry find(long id) {
        return seoEntryRepository.findById(id).orElseThrow(() -> new NotFoundException("SeoEntry", id));
    }
}
