package com.example.catalog.campaign.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CampaignSettingService {

    private final CampaignSettingRepository campaignSettingRepository;

    public CampaignSettingService(CampaignSettingRepository campaignSettingRepository) {
        this.campaignSettingRepository = campaignSettingRepository;
    }

    @Transactional
    public CampaignSettingResponse create(CampaignSettingRequest request) {
        return CampaignSettingResponse.from(campaignSettingRepository.save(new CampaignSetting(request.title(), request.active(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public CampaignSettingResponse get(long id) {
        return CampaignSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CampaignSettingResponse> list() {
        return campaignSettingRepository.findAll().stream().map(CampaignSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CampaignSettingResponse> recent(int limit) {
        return campaignSettingRepository.findAll().stream()
                .sorted(Comparator.comparing(CampaignSetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(CampaignSettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(64));
        return (int) campaignSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private CampaignSetting find(long id) {
        return campaignSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("CampaignSetting", id));
    }
}
