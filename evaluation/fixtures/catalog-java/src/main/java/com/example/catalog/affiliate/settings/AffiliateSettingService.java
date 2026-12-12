package com.example.catalog.affiliate.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AffiliateSettingService {

    private final AffiliateSettingRepository affiliateSettingRepository;

    public AffiliateSettingService(AffiliateSettingRepository affiliateSettingRepository) {
        this.affiliateSettingRepository = affiliateSettingRepository;
    }

    @Transactional
    public AffiliateSettingResponse create(AffiliateSettingRequest request) {
        return AffiliateSettingResponse.from(affiliateSettingRepository.save(new AffiliateSetting(request.label(), request.source(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public AffiliateSettingResponse get(long id) {
        return AffiliateSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AffiliateSettingResponse> list() {
        return affiliateSettingRepository.findAll().stream().map(AffiliateSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AffiliateSettingResponse> recent(int limit) {
        return affiliateSettingRepository.findAll().stream()
                .sorted(Comparator.comparing(AffiliateSetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(AffiliateSettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(89));
        return (int) affiliateSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private AffiliateSetting find(long id) {
        return affiliateSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("AffiliateSetting", id));
    }
}
