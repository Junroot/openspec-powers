package com.example.catalog.reporting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.catalog.order.Order;
import com.example.catalog.order.OrderRepository;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReportingTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void salesAreGroupedByItemAndSortedByRevenue() throws Exception {
        orderRepository.deleteAll();
        orderRepository.save(new Order(11L, 1, 1000, Instant.parse("2026-03-01T10:00:00Z")));
        orderRepository.save(new Order(12L, 2, 5000, Instant.parse("2026-03-01T11:00:00Z")));
        orderRepository.save(new Order(11L, 3, 3000, Instant.parse("2026-03-02T11:00:00Z")));

        mvc.perform(get("/reports/sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].itemId").value(12))
                .andExpect(jsonPath("$[1].itemId").value(11))
                .andExpect(jsonPath("$[1].units").value(4))
                .andExpect(jsonPath("$[1].revenueWon").value(4000));
    }

    @Test
    void legacyReportListsOrdersWithSlashDates() throws Exception {
        orderRepository.deleteAll();
        Order saved = orderRepository.save(new Order(11L, 1, 1000, Instant.parse("2026-03-01T10:00:00Z")));

        mvc.perform(get("/reports/legacy/orders"))
                .andExpect(status().isOk())
                .andExpect(content().string("2026/03/01 " + saved.getId() + " 1000\n"));
    }
}
