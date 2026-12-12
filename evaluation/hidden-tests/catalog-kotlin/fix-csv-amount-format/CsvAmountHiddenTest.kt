package com.example.catalog.order

import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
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
class CsvAmountHiddenTest(
    @Autowired val mvc: MockMvc,
    @Autowired val orderRepository: OrderRepository,
) {

    private fun newOrder(): Long =
        orderRepository.save(Order(1L, 2, 1_234_000, Instant.parse("2026-03-01T00:00:00Z"))).id!!

    @Test
    fun csvAmountsArePlainDigits() {
        val id = newOrder()

        val csv = mvc.perform(get("/orders/export.csv"))
            .andExpect(status().isOk)
            .andReturn().response.contentAsString
        val row = csv.lines().first { it.startsWith("$id,") }

        assertEquals("1234000", row.split(",", limit = 4)[3])
    }

    @Test
    fun summaryKeepsSeparators() {
        val id = newOrder()

        mvc.perform(get("/orders/$id/summary"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.total").value("1,234,000"))
    }

    @Test
    fun invoiceKeepsSeparators() {
        val id = newOrder()

        mvc.perform(get("/invoices/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.amount").value("1,234,000"))
    }
}
