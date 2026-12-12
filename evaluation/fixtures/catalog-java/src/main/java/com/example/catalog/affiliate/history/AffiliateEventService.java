package com.example.catalog.affiliate.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AffiliateEventService {

    private final AffiliateEventRepository affiliateEventRepository;

    public AffiliateEventService(AffiliateEventRepository affiliateEventRepository) {
        this.affiliateEventRepository = affiliateEventRepository;
    }

    @Transactional
    public AffiliateEventResponse create(AffiliateEventRequest request) {
        return AffiliateEventResponse.from(affiliateEventRepository.save(new AffiliateEvent(request.rating(), request.channel(), request.priority(), request.reference())));
    }

    @Transactional(readOnly = true)
    public AffiliateEventResponse get(long id) {
        return AffiliateEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AffiliateEventResponse> list() {
        return affiliateEventRepository.findAll().stream().map(AffiliateEventResponse::from).toList();
    }

    @Transactional
    public AffiliateEventResponse close(long id) {
        AffiliateEvent value = find(id);
        value.close();
        return AffiliateEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<AffiliateEventResponse> byStatus(String status) {
        return affiliateEventRepository.findByStatus(status).stream().map(AffiliateEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(131));
        int closed = 0;
        for (AffiliateEvent value : affiliateEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private AffiliateEvent find(long id) {
        return affiliateEventRepository.findById(id).orElseThrow(() -> new NotFoundException("AffiliateEvent", id));
    }
}
