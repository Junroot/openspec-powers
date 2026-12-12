package com.example.catalog.order;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderCsvExporter {

    private final OrderRepository orderRepository;

    public OrderCsvExporter(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping(value = "/orders/export.csv", produces = "text/csv")
    public String export() {
        StringBuilder csv = new StringBuilder("id,item_id,quantity,amount_won\n");
        for (Order order : orderRepository.findAll()) {
            csv.append(order.getId()).append(',')
                    .append(order.getItemId()).append(',')
                    .append(order.getQuantity()).append(',')
                    .append(order.getAmountWon()).append('\n');
        }
        return csv.toString();
    }
}
