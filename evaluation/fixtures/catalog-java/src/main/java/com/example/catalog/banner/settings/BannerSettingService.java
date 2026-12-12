package com.example.catalog.banner.settings;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BannerSettingService {

    private final BannerSettingRepository bannerSettingRepository;

    public BannerSettingService(BannerSettingRepository bannerSettingRepository) {
        this.bannerSettingRepository = bannerSettingRepository;
    }

    @Transactional
    public BannerSettingResponse create(BannerSettingRequest request) {
        return BannerSettingResponse.from(bannerSettingRepository.save(new BannerSetting(request.title(), request.note(), request.channel(), request.customerId(), request.source())));
    }

    @Transactional(readOnly = true)
    public BannerSettingResponse get(long id) {
        return BannerSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<BannerSettingResponse> list() {
        return bannerSettingRepository.findAll().stream().map(BannerSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return bannerSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(BannerSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) bannerSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public BannerSettingResponse recordEvent(String payload) {
        return BannerSettingResponse.from(bannerSettingRepository.save(BannerSetting.fromEvent(payload)));
    }

    private BannerSetting find(long id) {
        return bannerSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("BannerSetting", id));
    }
}
