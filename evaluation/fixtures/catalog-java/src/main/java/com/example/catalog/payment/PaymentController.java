package com.example.catalog.payment;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentMaintenance paymentMaintenance;

    public PaymentController(PaymentService paymentService, PaymentMaintenance paymentMaintenance) {
        this.paymentService = paymentService;
        this.paymentMaintenance = paymentMaintenance;
    }

    @GetMapping
    public List<PaymentResponse> list() {
        return paymentService.list();
    }

    @GetMapping("/{id}")
    public PaymentResponse get(@PathVariable long id) {
        return paymentService.get(id);
    }

    @PostMapping
    public PaymentResponse create(@RequestBody PaymentRequest request) {
        return paymentService.create(request);
    }

    @GetMapping("/recent")
    public List<PaymentResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return paymentService.recent(limit);
    }

    @GetMapping("/badges/{categoryId}")
    public PaymentBadge badge(@PathVariable long categoryId) {
        return paymentService.badge(categoryId);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return paymentMaintenance.expireStale(days);
    }
}
