package com.example.catalog.campaign;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;

    public CampaignService(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    @Transactional
    public CampaignResponse create(CampaignRequest request) {
        return CampaignResponse.from(campaignRepository.save(new Campaign(request.note(), request.reason(), request.active(), request.locale(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public CampaignResponse get(long id) {
        return CampaignResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CampaignResponse> list() {
        return campaignRepository.findAll().stream().map(CampaignResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CampaignResponse> recent(int limit) {
        return campaignRepository.findAll().stream()
                .sorted(Comparator.comparing(Campaign::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(CampaignResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(110));
        return (int) campaignRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private Campaign find(long id) {
        return campaignRepository.findById(id).orElseThrow(() -> new NotFoundException("Campaign", id));
    }
}
