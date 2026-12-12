package com.example.catalog.loyalty.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoyaltySettingService {

    private final LoyaltySettingRepository loyaltySettingRepository;

    public LoyaltySettingService(LoyaltySettingRepository loyaltySettingRepository) {
        this.loyaltySettingRepository = loyaltySettingRepository;
    }

    @Transactional
    public LoyaltySettingResponse create(LoyaltySettingRequest request) {
        return LoyaltySettingResponse.from(loyaltySettingRepository.save(new LoyaltySetting(request.points(), request.reason(), request.locale(), request.reference(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public LoyaltySettingResponse get(long id) {
        return LoyaltySettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<LoyaltySettingResponse> list() {
        return loyaltySettingRepository.findAll().stream().map(LoyaltySettingResponse::from).toList();
    }

    @Transactional
    public LoyaltySettingResponse close(long id) {
        LoyaltySetting value = find(id);
        value.close();
        return LoyaltySettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<LoyaltySettingResponse> byStatus(String status) {
        return loyaltySettingRepository.findByStatus(status).stream().map(LoyaltySettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(78));
        int closed = 0;
        for (LoyaltySetting value : loyaltySettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private LoyaltySetting find(long id) {
        return loyaltySettingRepository.findById(id).orElseThrow(() -> new NotFoundException("LoyaltySetting", id));
    }
}
