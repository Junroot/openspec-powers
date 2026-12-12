package com.example.catalog.order;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderSummaryService {

    private final OrderRepository orderRepository;

    public OrderSummaryService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public OrderSummary summarize() {
        long count = 0;
        long total = 0;
        for (Order order : orderRepository.findAll()) {
            count++;
            total += order.getAmountWon();
        }
        return new OrderSummary(count, total);
    }
}
