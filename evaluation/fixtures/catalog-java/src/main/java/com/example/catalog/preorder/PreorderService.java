package com.example.catalog.preorder;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreorderService {

    private final PreorderRepository preorderRepository;

    public PreorderService(PreorderRepository preorderRepository) {
        this.preorderRepository = preorderRepository;
    }

    @Transactional
    public PreorderResponse create(PreorderRequest request) {
        return PreorderResponse.from(preorderRepository.save(new Preorder(request.label(), request.reason(), request.attempts(), request.source())));
    }

    @Transactional(readOnly = true)
    public PreorderResponse get(long id) {
        return PreorderResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PreorderResponse> list() {
        return preorderRepository.findAll().stream().map(PreorderResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<Preorder> old = preorderRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        preorderRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(104);
    }

    private Preorder find(long id) {
        return preorderRepository.findById(id).orElseThrow(() -> new NotFoundException("Preorder", id));
    }
}
