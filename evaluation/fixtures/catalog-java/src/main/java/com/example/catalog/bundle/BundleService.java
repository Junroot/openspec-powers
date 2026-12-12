package com.example.catalog.bundle;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BundleService {

    private final BundleRepository bundleRepository;

    public BundleService(BundleRepository bundleRepository) {
        this.bundleRepository = bundleRepository;
    }

    @Transactional
    public BundleResponse create(BundleRequest request) {
        return BundleResponse.from(bundleRepository.save(new Bundle(request.points(), request.quantity(), request.priority(), request.reference(), request.source())));
    }

    @Transactional(readOnly = true)
    public BundleResponse get(long id) {
        return BundleResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<BundleResponse> list() {
        return bundleRepository.findAll().stream().map(BundleResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return bundleRepository.findAll().stream()
                .collect(Collectors.groupingBy(Bundle::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) bundleRepository.countByStatus("OPEN");
    }

    @Transactional
    public BundleResponse recordEvent(String payload) {
        return BundleResponse.from(bundleRepository.save(Bundle.fromEvent(payload)));
    }

    private Bundle find(long id) {
        return bundleRepository.findById(id).orElseThrow(() -> new NotFoundException("Bundle", id));
    }
}
