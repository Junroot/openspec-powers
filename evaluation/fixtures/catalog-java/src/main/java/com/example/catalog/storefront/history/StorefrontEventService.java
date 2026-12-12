package com.example.catalog.storefront.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StorefrontEventService {

    private final StorefrontEventRepository storefrontEventRepository;

    public StorefrontEventService(StorefrontEventRepository storefrontEventRepository) {
        this.storefrontEventRepository = storefrontEventRepository;
    }

    @Transactional
    public StorefrontEventResponse create(StorefrontEventRequest request) {
        return StorefrontEventResponse.from(storefrontEventRepository.save(new StorefrontEvent(request.channel(), request.region(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public StorefrontEventResponse get(long id) {
        return StorefrontEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<StorefrontEventResponse> list() {
        return storefrontEventRepository.findAll().stream().map(StorefrontEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<StorefrontEventResponse> recent(int limit) {
        return storefrontEventRepository.findAll().stream()
                .sorted(Comparator.comparing(StorefrontEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(StorefrontEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(31));
        return (int) storefrontEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private StorefrontEvent find(long id) {
        return storefrontEventRepository.findById(id).orElseThrow(() -> new NotFoundException("StorefrontEvent", id));
    }
}
