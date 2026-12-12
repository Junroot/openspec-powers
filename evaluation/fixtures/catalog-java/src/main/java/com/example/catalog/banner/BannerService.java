package com.example.catalog.banner;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BannerService {

    private final BannerRepository bannerRepository;

    public BannerService(BannerRepository bannerRepository) {
        this.bannerRepository = bannerRepository;
    }

    @Transactional
    public BannerResponse create(BannerRequest request) {
        return BannerResponse.from(bannerRepository.save(new Banner(request.points(), request.label(), request.active(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public BannerResponse get(long id) {
        return BannerResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<BannerResponse> list() {
        return bannerRepository.findAll().stream().map(BannerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return bannerRepository.findAll().stream()
                .collect(Collectors.groupingBy(Banner::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) bannerRepository.countByStatus("OPEN");
    }

    @Transactional
    public BannerResponse recordEvent(String payload) {
        return BannerResponse.from(bannerRepository.save(Banner.fromEvent(payload)));
    }

    private Banner find(long id) {
        return bannerRepository.findById(id).orElseThrow(() -> new NotFoundException("Banner", id));
    }
}
