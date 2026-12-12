package com.example.catalog.storefront;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StorefrontService {

    private final StorefrontRepository storefrontRepository;

    public StorefrontService(StorefrontRepository storefrontRepository) {
        this.storefrontRepository = storefrontRepository;
    }

    @Transactional
    public StorefrontResponse create(StorefrontRequest request) {
        return StorefrontResponse.from(storefrontRepository.save(new Storefront(request.title(), request.region(), request.customerId(), request.active())));
    }

    @Transactional(readOnly = true)
    public StorefrontResponse get(long id) {
        return StorefrontResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<StorefrontResponse> list() {
        return storefrontRepository.findAll().stream().map(StorefrontResponse::from).toList();
    }

    @Transactional
    public StorefrontResponse close(long id) {
        Storefront value = find(id);
        value.close();
        return StorefrontResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<StorefrontResponse> byStatus(String status) {
        return storefrontRepository.findByStatus(status).stream().map(StorefrontResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(23));
        int closed = 0;
        for (Storefront value : storefrontRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private Storefront find(long id) {
        return storefrontRepository.findById(id).orElseThrow(() -> new NotFoundException("Storefront", id));
    }
}
