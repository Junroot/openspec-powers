package com.example.catalog.bundle.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BundleEventService {

    private final BundleEventRepository bundleEventRepository;

    public BundleEventService(BundleEventRepository bundleEventRepository) {
        this.bundleEventRepository = bundleEventRepository;
    }

    @Transactional
    public BundleEventResponse create(BundleEventRequest request) {
        return BundleEventResponse.from(bundleEventRepository.save(new BundleEvent(request.note(), request.rating(), request.label(), request.region())));
    }

    @Transactional(readOnly = true)
    public BundleEventResponse get(long id) {
        return BundleEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<BundleEventResponse> list() {
        return bundleEventRepository.findAll().stream().map(BundleEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<BundleEvent> old = bundleEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        bundleEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(113);
    }

    private BundleEvent find(long id) {
        return bundleEventRepository.findById(id).orElseThrow(() -> new NotFoundException("BundleEvent", id));
    }
}
