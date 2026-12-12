package com.example.catalog.payment.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentEventService {

    private final PaymentEventRepository paymentEventRepository;

    public PaymentEventService(PaymentEventRepository paymentEventRepository) {
        this.paymentEventRepository = paymentEventRepository;
    }

    @Transactional
    public PaymentEventResponse create(PaymentEventRequest request) {
        return PaymentEventResponse.from(paymentEventRepository.save(new PaymentEvent(request.title(), request.region(), request.customerId())));
    }

    @Transactional(readOnly = true)
    public PaymentEventResponse get(long id) {
        return PaymentEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PaymentEventResponse> list() {
        return paymentEventRepository.findAll().stream().map(PaymentEventResponse::from).toList();
    }

    @Transactional
    public PaymentEventResponse close(long id) {
        PaymentEvent value = find(id);
        value.close();
        return PaymentEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<PaymentEventResponse> byStatus(String status) {
        return paymentEventRepository.findByStatus(status).stream().map(PaymentEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(131));
        int closed = 0;
        for (PaymentEvent value : paymentEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private PaymentEvent find(long id) {
        return paymentEventRepository.findById(id).orElseThrow(() -> new NotFoundException("PaymentEvent", id));
    }
}
