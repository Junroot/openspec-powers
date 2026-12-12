package com.example.catalog.partner.settings;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartnerSettingService {

    private final PartnerSettingRepository partnerSettingRepository;

    public PartnerSettingService(PartnerSettingRepository partnerSettingRepository) {
        this.partnerSettingRepository = partnerSettingRepository;
    }

    @Transactional
    public PartnerSettingResponse create(PartnerSettingRequest request) {
        return PartnerSettingResponse.from(partnerSettingRepository.save(new PartnerSetting(request.note(), request.quantity(), request.amountCents(), request.active(), request.reference())));
    }

    @Transactional(readOnly = true)
    public PartnerSettingResponse get(long id) {
        return PartnerSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PartnerSettingResponse> list() {
        return partnerSettingRepository.findAll().stream().map(PartnerSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return partnerSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(PartnerSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) partnerSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public PartnerSettingResponse recordEvent(String payload) {
        return PartnerSettingResponse.from(partnerSettingRepository.save(PartnerSetting.fromEvent(payload)));
    }

    private PartnerSetting find(long id) {
        return partnerSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("PartnerSetting", id));
    }
}
