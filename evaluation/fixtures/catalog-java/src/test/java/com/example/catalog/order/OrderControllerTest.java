package com.example.catalog.order;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class OrderControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void getReturnsOrder() throws Exception {
        Order saved = orderRepository.save(new Order(7L, 3, 4500, Instant.parse("2026-03-01T15:30:00Z")));

        mvc.perform(get("/orders/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemId").value(7))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.amountWon").value(4500))
                .andExpect(jsonPath("$.createdAt").value("2026-03-01T15:30:00Z"));
    }

    @Test
    void getMissingOrderIs404() throws Exception {
        mvc.perform(get("/orders/999999")).andExpect(status().isNotFound());
    }

    @Test
    void exportListsOrdersAfterHeader() throws Exception {
        orderRepository.deleteAll();
        Order saved = orderRepository.save(new Order(8L, 2, 1200, Instant.parse("2026-03-01T15:30:00Z")));

        mvc.perform(get("/orders/export.csv"))
                .andExpect(status().isOk())
                .andExpect(content().string("id,item_id,quantity,amount_won\n" + saved.getId() + ",8,2,1200\n"));
    }

    @Test
    void summaryTotalsOrders() throws Exception {
        orderRepository.deleteAll();
        orderRepository.save(new Order(8L, 1, 1000, Instant.parse("2026-03-01T15:30:00Z")));
        orderRepository.save(new Order(9L, 2, 2500, Instant.parse("2026-03-02T15:30:00Z")));

        mvc.perform(get("/orders/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderCount").value(2))
                .andExpect(jsonPath("$.totalAmountWon").value(3500));
    }
}
