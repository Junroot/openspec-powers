package com.example.catalog.order

import java.time.Instant
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderExportTest(
    @Autowired val mvc: MockMvc,
    @Autowired val orderRepository: OrderRepository,
) {

    @Test
    fun exportListsOrdersAfterHeader() {
        orderRepository.deleteAll()
        val saved = orderRepository.save(Order(8L, 2, 800, Instant.parse("2026-03-01T15:30:00Z")))

        mvc.perform(get("/orders/export.csv"))
            .andExpect(status().isOk)
            .andExpect(content().string("id,item_id,quantity,amount_won\n${saved.id},8,2,800\n"))
    }

    @Test
    fun exportOfNoOrdersIsJustTheHeader() {
        orderRepository.deleteAll()

        mvc.perform(get("/orders/export.csv"))
            .andExpect(content().string("id,item_id,quantity,amount_won\n"))
    }

    @Test
    fun summaryTotalsOrders() {
        orderRepository.deleteAll()
        orderRepository.save(Order(8L, 1, 1_000, Instant.parse("2026-03-01T15:30:00Z")))
        orderRepository.save(Order(9L, 2, 2_500, Instant.parse("2026-03-02T15:30:00Z")))

        mvc.perform(get("/orders/summary"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.orderCount").value(2))
            .andExpect(jsonPath("$.totalAmountWon").value(3_500))
    }
}
