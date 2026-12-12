package com.example.catalog.checkout;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

    private final CheckoutRepository checkoutRepository;

    public CheckoutService(CheckoutRepository checkoutRepository) {
        this.checkoutRepository = checkoutRepository;
    }

    @Transactional
    public CheckoutResponse create(CheckoutRequest request) {
        return CheckoutResponse.from(checkoutRepository.save(new Checkout(request.region(), request.customerId(), request.locale())));
    }

    @Transactional(readOnly = true)
    public CheckoutResponse get(long id) {
        return CheckoutResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CheckoutResponse> list() {
        return checkoutRepository.findAll().stream().map(CheckoutResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return checkoutRepository.findAll().stream()
                .collect(Collectors.groupingBy(Checkout::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) checkoutRepository.countByStatus("OPEN");
    }

    @Transactional
    public CheckoutResponse recordEvent(String payload) {
        return CheckoutResponse.from(checkoutRepository.save(Checkout.fromEvent(payload)));
    }

    private Checkout find(long id) {
        return checkoutRepository.findById(id).orElseThrow(() -> new NotFoundException("Checkout", id));
    }
}
