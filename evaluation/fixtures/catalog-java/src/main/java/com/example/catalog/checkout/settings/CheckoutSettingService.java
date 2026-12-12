package com.example.catalog.checkout.settings;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutSettingService {

    private final CheckoutSettingRepository checkoutSettingRepository;

    public CheckoutSettingService(CheckoutSettingRepository checkoutSettingRepository) {
        this.checkoutSettingRepository = checkoutSettingRepository;
    }

    @Transactional
    public CheckoutSettingResponse create(CheckoutSettingRequest request) {
        return CheckoutSettingResponse.from(checkoutSettingRepository.save(new CheckoutSetting(request.region(), request.locale(), request.reference(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public CheckoutSettingResponse get(long id) {
        return CheckoutSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CheckoutSettingResponse> list() {
        return checkoutSettingRepository.findAll().stream().map(CheckoutSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return checkoutSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(CheckoutSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) checkoutSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public CheckoutSettingResponse recordEvent(String payload) {
        return CheckoutSettingResponse.from(checkoutSettingRepository.save(CheckoutSetting.fromEvent(payload)));
    }

    private CheckoutSetting find(long id) {
        return checkoutSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("CheckoutSetting", id));
    }
}
