package com.example.catalog.payment.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments/history")
public class PaymentEventController {

    private final PaymentEventService paymentEventService;

    public PaymentEventController(PaymentEventService paymentEventService) {
        this.paymentEventService = paymentEventService;
    }

    @GetMapping
    public List<PaymentEventResponse> list() {
        return paymentEventService.list();
    }

    @GetMapping("/{id}")
    public PaymentEventResponse get(@PathVariable long id) {
        return paymentEventService.get(id);
    }

    @PostMapping
    public PaymentEventResponse create(@RequestBody PaymentEventRequest request) {
        return paymentEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public PaymentEventResponse close(@PathVariable long id) {
        return paymentEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<PaymentEventResponse> byStatus(@RequestParam String status) {
        return paymentEventService.byStatus(status);
    }
}
