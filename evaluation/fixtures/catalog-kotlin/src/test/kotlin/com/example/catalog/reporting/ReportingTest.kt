package com.example.catalog.reporting

import com.example.catalog.order.Order
import com.example.catalog.order.OrderRepository
import java.time.Instant
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReportingTest(
    @Autowired val mvc: MockMvc,
    @Autowired val orderRepository: OrderRepository,
) {

    @Test
    fun salesAreGroupedByItemAndRankedByRevenue() {
        orderRepository.deleteAll()
        orderRepository.save(Order(1L, 2, 2_000, Instant.parse("2026-03-01T15:30:00Z")))
        orderRepository.save(Order(2L, 1, 9_000, Instant.parse("2026-03-01T16:30:00Z")))
        orderRepository.save(Order(1L, 3, 3_000, Instant.parse("2026-03-02T16:30:00Z")))

        mvc.perform(get("/reports/sales"))
            .andExpect(jsonPath("$[0].itemId").value(2))
            .andExpect(jsonPath("$[0].revenueWon").value(9_000))
            .andExpect(jsonPath("$[1].itemId").value(1))
            .andExpect(jsonPath("$[1].units").value(5))
            .andExpect(jsonPath("$[1].revenueWon").value(5_000))
    }

    @Test
    fun legacyReportListsOneLinePerOrder() {
        orderRepository.deleteAll()
        val saved = orderRepository.save(Order(1L, 1, 4_500, Instant.parse("2026-03-01T15:30:00Z")))

        mvc.perform(get("/reports/legacy/orders"))
            .andExpect(content().string("2026/03/01 ${saved.id} 4500\n"))
    }
}
