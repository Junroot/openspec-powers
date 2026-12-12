package com.example.catalog.procurement.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseRequestEventService {

    private final PurchaseRequestEventRepository purchaseRequestEventRepository;

    public PurchaseRequestEventService(PurchaseRequestEventRepository purchaseRequestEventRepository) {
        this.purchaseRequestEventRepository = purchaseRequestEventRepository;
    }

    @Transactional
    public PurchaseRequestEventResponse create(PurchaseRequestEventRequest request) {
        return PurchaseRequestEventResponse.from(purchaseRequestEventRepository.save(new PurchaseRequestEvent(request.channel(), request.reason(), request.locale(), request.reference(), request.source())));
    }

    @Transactional(readOnly = true)
    public PurchaseRequestEventResponse get(long id) {
        return PurchaseRequestEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestEventResponse> list() {
        return purchaseRequestEventRepository.findAll().stream().map(PurchaseRequestEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestEventResponse> recent(int limit) {
        return purchaseRequestEventRepository.findAll().stream()
                .sorted(Comparator.comparing(PurchaseRequestEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(PurchaseRequestEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(127));
        return (int) purchaseRequestEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private PurchaseRequestEvent find(long id) {
        return purchaseRequestEventRepository.findById(id).orElseThrow(() -> new NotFoundException("PurchaseRequestEvent", id));
    }
}
