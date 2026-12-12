package com.example.catalog.campaign.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CampaignEventService {

    private final CampaignEventRepository campaignEventRepository;

    public CampaignEventService(CampaignEventRepository campaignEventRepository) {
        this.campaignEventRepository = campaignEventRepository;
    }

    @Transactional
    public CampaignEventResponse create(CampaignEventRequest request) {
        return CampaignEventResponse.from(campaignEventRepository.save(new CampaignEvent(request.label(), request.locale(), request.attempts(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public CampaignEventResponse get(long id) {
        return CampaignEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CampaignEventResponse> list() {
        return campaignEventRepository.findAll().stream().map(CampaignEventResponse::from).toList();
    }

    @Transactional
    public CampaignEventResponse close(long id) {
        CampaignEvent value = find(id);
        value.close();
        return CampaignEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<CampaignEventResponse> byStatus(String status) {
        return campaignEventRepository.findByStatus(status).stream().map(CampaignEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(55));
        int closed = 0;
        for (CampaignEvent value : campaignEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private CampaignEvent find(long id) {
        return campaignEventRepository.findById(id).orElseThrow(() -> new NotFoundException("CampaignEvent", id));
    }
}
