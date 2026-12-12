package com.example.catalog.reporting;

import com.example.catalog.order.Order;
import com.example.catalog.order.OrderRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalesReportService {

    private final OrderRepository orderRepository;

    public SalesReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<SalesLine> salesByItem() {
        Map<Long, long[]> totals = new TreeMap<>();
        for (Order order : orderRepository.findAll()) {
            long[] line = totals.computeIfAbsent(order.getItemId(), id -> new long[2]);
            line[0] += order.getQuantity();
            line[1] += order.getAmountWon();
        }
        return totals.entrySet().stream()
                .map(e -> new SalesLine(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .sorted(Comparator.comparingLong(SalesLine::revenueWon).reversed())
                .toList();
    }
}
