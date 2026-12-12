package com.example.catalog.reporting.legacy;

import com.example.catalog.order.OrderRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LegacyReportController {

    private final OrderRepository orderRepository;
    private final LegacyOrderReport report = new LegacyOrderReport();

    public LegacyReportController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping(value = "/reports/legacy/orders", produces = "text/plain")
    public String orders() {
        return report.render(orderRepository.findAll());
    }
}
