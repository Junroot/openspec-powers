package com.example.catalog.order

import java.time.Instant
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val orderRepository: OrderRepository,
) {

    @Test
    fun getReturnsOrderWithZonedCreatedAt() {
        val saved = orderRepository.save(
            Order(7L, 3, 4500, Instant.parse("2026-03-01T15:30:00Z"), customerZone = "Asia/Seoul")
        )

        mvc.perform(get("/orders/${saved.id}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.itemId").value(7))
            .andExpect(jsonPath("$.quantity").value(3))
            .andExpect(jsonPath("$.amountWon").value(4500))
            .andExpect(jsonPath("$.createdAt").value("2026-03-02 00:30"))
    }

    @Test
    fun getMissingOrderIs404() {
        mvc.perform(get("/orders/999999")).andExpect(status().isNotFound)
    }
}
