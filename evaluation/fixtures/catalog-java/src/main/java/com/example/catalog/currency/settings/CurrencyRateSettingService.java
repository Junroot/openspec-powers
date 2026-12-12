package com.example.catalog.currency.settings;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CurrencyRateSettingService {

    private final CurrencyRateSettingRepository currencyRateSettingRepository;

    public CurrencyRateSettingService(CurrencyRateSettingRepository currencyRateSettingRepository) {
        this.currencyRateSettingRepository = currencyRateSettingRepository;
    }

    @Transactional
    public CurrencyRateSettingResponse create(CurrencyRateSettingRequest request) {
        return CurrencyRateSettingResponse.from(currencyRateSettingRepository.save(new CurrencyRateSetting(request.rating(), request.priority(), request.customerId(), request.active())));
    }

    @Transactional(readOnly = true)
    public CurrencyRateSettingResponse get(long id) {
        return CurrencyRateSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CurrencyRateSettingResponse> list() {
        return currencyRateSettingRepository.findAll().stream().map(CurrencyRateSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return currencyRateSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(CurrencyRateSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) currencyRateSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public CurrencyRateSettingResponse recordEvent(String payload) {
        return CurrencyRateSettingResponse.from(currencyRateSettingRepository.save(CurrencyRateSetting.fromEvent(payload)));
    }

    private CurrencyRateSetting find(long id) {
        return currencyRateSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("CurrencyRateSetting", id));
    }
}
