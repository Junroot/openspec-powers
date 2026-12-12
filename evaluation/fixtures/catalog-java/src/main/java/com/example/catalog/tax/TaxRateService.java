package com.example.catalog.tax;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaxRateService {

    private final TaxRateRepository taxRateRepository;

    public TaxRateService(TaxRateRepository taxRateRepository) {
        this.taxRateRepository = taxRateRepository;
    }

    @Transactional
    public TaxRateResponse create(TaxRateRequest request) {
        return TaxRateResponse.from(taxRateRepository.save(new TaxRate(request.rating(), request.amountCents(), request.active(), request.attempts(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public TaxRateResponse get(long id) {
        return TaxRateResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<TaxRateResponse> list() {
        return taxRateRepository.findAll().stream().map(TaxRateResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<TaxRate> old = taxRateRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        taxRateRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(164);
    }

    private TaxRate find(long id) {
        return taxRateRepository.findById(id).orElseThrow(() -> new NotFoundException("TaxRate", id));
    }
}
