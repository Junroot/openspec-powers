package com.example.catalog.partner;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartnerService {

    private final PartnerRepository partnerRepository;

    public PartnerService(PartnerRepository partnerRepository) {
        this.partnerRepository = partnerRepository;
    }

    @Transactional
    public PartnerResponse create(PartnerRequest request) {
        return PartnerResponse.from(partnerRepository.save(new Partner(request.title(), request.rating(), request.region(), request.reference())));
    }

    @Transactional(readOnly = true)
    public PartnerResponse get(long id) {
        return PartnerResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PartnerResponse> list() {
        return partnerRepository.findAll().stream().map(PartnerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return partnerRepository.findAll().stream()
                .collect(Collectors.groupingBy(Partner::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) partnerRepository.countByStatus("OPEN");
    }

    @Transactional
    public PartnerResponse recordEvent(String payload) {
        return PartnerResponse.from(partnerRepository.save(Partner.fromEvent(payload)));
    }

    private Partner find(long id) {
        return partnerRepository.findById(id).orElseThrow(() -> new NotFoundException("Partner", id));
    }
}
