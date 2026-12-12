package com.example.catalog.banner.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BannerEventService {

    private final BannerEventRepository bannerEventRepository;

    public BannerEventService(BannerEventRepository bannerEventRepository) {
        this.bannerEventRepository = bannerEventRepository;
    }

    @Transactional
    public BannerEventResponse create(BannerEventRequest request) {
        return BannerEventResponse.from(bannerEventRepository.save(new BannerEvent(request.note(), request.points(), request.channel())));
    }

    @Transactional(readOnly = true)
    public BannerEventResponse get(long id) {
        return BannerEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<BannerEventResponse> list() {
        return bannerEventRepository.findAll().stream().map(BannerEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<BannerEvent> old = bannerEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        bannerEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(94);
    }

    private BannerEvent find(long id) {
        return bannerEventRepository.findById(id).orElseThrow(() -> new NotFoundException("BannerEvent", id));
    }
}
