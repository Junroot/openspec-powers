package com.example.catalog.payment.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments/settings")
public class PaymentSettingController {

    private final PaymentSettingService paymentSettingService;

    public PaymentSettingController(PaymentSettingService paymentSettingService) {
        this.paymentSettingService = paymentSettingService;
    }

    @GetMapping
    public List<PaymentSettingResponse> list() {
        return paymentSettingService.list();
    }

    @GetMapping("/{id}")
    public PaymentSettingResponse get(@PathVariable long id) {
        return paymentSettingService.get(id);
    }

    @PostMapping
    public PaymentSettingResponse create(@RequestBody PaymentSettingRequest request) {
        return paymentSettingService.create(request);
    }

    @GetMapping("/recent")
    public List<PaymentSettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return paymentSettingService.recent(limit);
    }

    @GetMapping("/{id}/item")
    public PaymentSettingItemView item(@PathVariable long id) {
        return paymentSettingService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public PaymentSettingPriceView price(@PathVariable long id) {
        return paymentSettingService.priceView(id);
    }
}
