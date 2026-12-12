package com.example.catalog.alert.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockAlertEventService {

    private final StockAlertEventRepository stockAlertEventRepository;

    public StockAlertEventService(StockAlertEventRepository stockAlertEventRepository) {
        this.stockAlertEventRepository = stockAlertEventRepository;
    }

    @Transactional
    public StockAlertEventResponse create(StockAlertEventRequest request) {
        return StockAlertEventResponse.from(stockAlertEventRepository.save(new StockAlertEvent(request.note(), request.region(), request.reference(), request.attempts(), request.source())));
    }

    @Transactional(readOnly = true)
    public StockAlertEventResponse get(long id) {
        return StockAlertEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<StockAlertEventResponse> list() {
        return stockAlertEventRepository.findAll().stream().map(StockAlertEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<StockAlertEvent> old = stockAlertEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        stockAlertEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(56);
    }

    private StockAlertEvent find(long id) {
        return stockAlertEventRepository.findById(id).orElseThrow(() -> new NotFoundException("StockAlertEvent", id));
    }
}
