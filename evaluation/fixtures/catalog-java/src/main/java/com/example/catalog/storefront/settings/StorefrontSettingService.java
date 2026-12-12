package com.example.catalog.storefront.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StorefrontSettingService {

    private final StorefrontSettingRepository storefrontSettingRepository;

    public StorefrontSettingService(StorefrontSettingRepository storefrontSettingRepository) {
        this.storefrontSettingRepository = storefrontSettingRepository;
    }

    @Transactional
    public StorefrontSettingResponse create(StorefrontSettingRequest request) {
        return StorefrontSettingResponse.from(storefrontSettingRepository.save(new StorefrontSetting(request.title(), request.points(), request.channel(), request.active(), request.locale())));
    }

    @Transactional(readOnly = true)
    public StorefrontSettingResponse get(long id) {
        return StorefrontSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<StorefrontSettingResponse> list() {
        return storefrontSettingRepository.findAll().stream().map(StorefrontSettingResponse::from).toList();
    }

    @Transactional
    public StorefrontSettingResponse close(long id) {
        StorefrontSetting value = find(id);
        value.close();
        return StorefrontSettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<StorefrontSettingResponse> byStatus(String status) {
        return storefrontSettingRepository.findByStatus(status).stream().map(StorefrontSettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(7));
        int closed = 0;
        for (StorefrontSetting value : storefrontSettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private StorefrontSetting find(long id) {
        return storefrontSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("StorefrontSetting", id));
    }
}
