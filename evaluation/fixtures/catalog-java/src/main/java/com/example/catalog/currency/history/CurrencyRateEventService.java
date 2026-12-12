package com.example.catalog.currency.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CurrencyRateEventService {

    private final CurrencyRateEventRepository currencyRateEventRepository;

    public CurrencyRateEventService(CurrencyRateEventRepository currencyRateEventRepository) {
        this.currencyRateEventRepository = currencyRateEventRepository;
    }

    @Transactional
    public CurrencyRateEventResponse create(CurrencyRateEventRequest request) {
        return CurrencyRateEventResponse.from(currencyRateEventRepository.save(new CurrencyRateEvent(request.note(), request.quantity(), request.reason(), request.attempts(), request.source())));
    }

    @Transactional(readOnly = true)
    public CurrencyRateEventResponse get(long id) {
        return CurrencyRateEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CurrencyRateEventResponse> list() {
        return currencyRateEventRepository.findAll().stream().map(CurrencyRateEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<CurrencyRateEvent> old = currencyRateEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        currencyRateEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(142);
    }

    private CurrencyRateEvent find(long id) {
        return currencyRateEventRepository.findById(id).orElseThrow(() -> new NotFoundException("CurrencyRateEvent", id));
    }
}
