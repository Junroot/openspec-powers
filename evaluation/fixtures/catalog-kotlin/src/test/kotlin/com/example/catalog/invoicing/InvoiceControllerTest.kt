package com.example.catalog.invoicing

import com.example.catalog.order.Order
import com.example.catalog.order.OrderRepository
import java.time.Instant
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InvoiceControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val orderRepository: OrderRepository,
) {

    @Test
    fun invoiceShowsGroupedAmount() {
        val saved = orderRepository.save(Order(1L, 1, 1_234_000, Instant.parse("2026-03-01T00:00:00Z")))

        mvc.perform(get("/invoices/${saved.id}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.orderId").value(saved.id!!))
            .andExpect(jsonPath("$.amount").value("1,234,000"))
    }

    @Test
    fun smallAmountHasNoSeparator() {
        val saved = orderRepository.save(Order(1L, 1, 950, Instant.parse("2026-03-01T00:00:00Z")))

        mvc.perform(get("/invoices/${saved.id}"))
            .andExpect(jsonPath("$.amount").value("950"))
    }

    @Test
    fun missingOrderIs404() {
        mvc.perform(get("/invoices/999999")).andExpect(status().isNotFound)
    }
}
