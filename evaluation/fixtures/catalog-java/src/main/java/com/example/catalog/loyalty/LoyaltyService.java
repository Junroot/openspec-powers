package com.example.catalog.loyalty;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoyaltyService {

    private final LoyaltyRepository loyaltyRepository;

    public LoyaltyService(LoyaltyRepository loyaltyRepository) {
        this.loyaltyRepository = loyaltyRepository;
    }

    @Transactional
    public LoyaltyResponse create(LoyaltyRequest request) {
        return LoyaltyResponse.from(loyaltyRepository.save(new Loyalty(request.points(), request.amountCents(), request.locale(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public LoyaltyResponse get(long id) {
        return LoyaltyResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<LoyaltyResponse> list() {
        return loyaltyRepository.findAll().stream().map(LoyaltyResponse::from).toList();
    }

    @Transactional
    public LoyaltyResponse close(long id) {
        Loyalty value = find(id);
        value.close();
        return LoyaltyResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<LoyaltyResponse> byStatus(String status) {
        return loyaltyRepository.findByStatus(status).stream().map(LoyaltyResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(11));
        int closed = 0;
        for (Loyalty value : loyaltyRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private Loyalty find(long id) {
        return loyaltyRepository.findById(id).orElseThrow(() -> new NotFoundException("Loyalty", id));
    }
}
