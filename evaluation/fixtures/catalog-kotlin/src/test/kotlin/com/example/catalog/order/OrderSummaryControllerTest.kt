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
class OrderSummaryControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val orderRepository: OrderRepository,
) {

    @Test
    fun summaryShowsGroupedTotal() {
        val saved = orderRepository.save(Order(1L, 2, 1_234_000, Instant.parse("2026-03-01T00:00:00Z")))

        mvc.perform(get("/orders/${saved.id}/summary"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(saved.id!!))
            .andExpect(jsonPath("$.total").value("1,234,000"))
    }
}
