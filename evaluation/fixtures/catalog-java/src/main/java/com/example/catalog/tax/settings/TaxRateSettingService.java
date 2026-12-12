package com.example.catalog.tax.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaxRateSettingService {

    private final TaxRateSettingRepository taxRateSettingRepository;

    public TaxRateSettingService(TaxRateSettingRepository taxRateSettingRepository) {
        this.taxRateSettingRepository = taxRateSettingRepository;
    }

    @Transactional
    public TaxRateSettingResponse create(TaxRateSettingRequest request) {
        return TaxRateSettingResponse.from(taxRateSettingRepository.save(new TaxRateSetting(request.title(), request.amountCents(), request.reference())));
    }

    @Transactional(readOnly = true)
    public TaxRateSettingResponse get(long id) {
        return TaxRateSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<TaxRateSettingResponse> list() {
        return taxRateSettingRepository.findAll().stream().map(TaxRateSettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<TaxRateSetting> old = taxRateSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        taxRateSettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(153);
    }

    private TaxRateSetting find(long id) {
        return taxRateSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("TaxRateSetting", id));
    }
}
