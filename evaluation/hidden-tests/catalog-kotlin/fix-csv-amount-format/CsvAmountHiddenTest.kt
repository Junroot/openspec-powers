package com.example.catalog.order

import com.example.catalog.customer.CustomerOrderRepository
import com.example.catalog.item.Item
import com.example.catalog.item.ItemRepository
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class CsvAmountHiddenTest(
    @Autowired val mvc: MockMvc,
    @Autowired val itemRepository: ItemRepository,
    @Autowired val orderRepository: OrderRepository,
    @Autowired val customerOrderRepository: CustomerOrderRepository,
) {

    private val createdOrders = mutableListOf<Long>()

    @AfterEach
    fun cleanUp() {
        createdOrders.forEach { id ->
            customerOrderRepository.deleteAll(customerOrderRepository.findAll().filter { it.orderId == id })
            orderRepository.deleteById(id)
        }
        createdOrders.clear()
    }

    /** Places a 1,234,000 won order through POST /orders and returns its id. */
    private fun placeOrder(): Long {
        val item = itemRepository.save(Item("Csv hidden ${UUID.randomUUID()}", 1_234_000))
        val body = mvc.perform(
            post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"itemId":${item.id},"quantity":1}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.amountWon").value(1_234_000))
            .andReturn().response.contentAsString
        val id = Regex(""""id"\s*:\s*(\d+)""").find(body)!!.groupValues[1].toLong()
        createdOrders += id
        return id
    }

    @Test
    fun csvAmountsArePlainDigits() {
        val id = placeOrder()

        val csv = mvc.perform(get("/orders/export.csv"))
            .andExpect(status().isOk)
            .andReturn().response.contentAsString
        val row = csv.lines().first { it.startsWith("$id,") }

        assertEquals("1234000", row.split(",", limit = 4)[3])
    }

    @Test
    fun invoiceKeepsSeparators() {
        val id = placeOrder()

        mvc.perform(get("/invoices/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.amount").value("1,234,000"))
    }

    @Test
    fun statementKeepsSeparators() {
        val id = placeOrder()
        val customerBody = mvc.perform(
            post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"Csv Hidden","email":"csv-${UUID.randomUUID()}@hidden.example"}"""),
        )
            .andExpect(status().isOk)
            .andReturn().response.contentAsString
        val customerId = Regex(""""id"\s*:\s*(\d+)""").find(customerBody)!!.groupValues[1].toLong()

        mvc.perform(put("/customers/$customerId/orders/$id")).andExpect(status().isOk)

        mvc.perform(get("/customers/$customerId/statement"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.lines.length()").value(1))
            .andExpect(jsonPath("$.lines[0].orderId").value(id))
            .andExpect(jsonPath("$.lines[0].total").value("1,234,000"))
    }
}
