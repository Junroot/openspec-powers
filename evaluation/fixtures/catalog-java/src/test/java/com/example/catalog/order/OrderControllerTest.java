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

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void getReturnsOrderWithZonedCreatedAt() throws Exception {
        Order order = new Order(7L, 3, 4500, Instant.parse("2026-03-01T15:30:00Z"));
        order.setCustomerZone("Asia/Seoul");
        Order saved = orderRepository.save(order);

        mvc.perform(get("/orders/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemId").value(7))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.amountWon").value(4500))
                .andExpect(jsonPath("$.createdAt").value("2026-03-02 00:30"));
    }

    @Test
    void getMissingOrderIs404() throws Exception {
        mvc.perform(get("/orders/999999")).andExpect(status().isNotFound());
    }

    @Test
    void exportStartsWithHeader() throws Exception {
        mvc.perform(get("/orders/export.csv"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.startsWith("id,item_id,quantity,amount_won\n")));
    }
}
