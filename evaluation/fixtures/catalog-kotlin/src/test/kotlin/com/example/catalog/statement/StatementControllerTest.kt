package com.example.catalog.statement

import com.example.catalog.customer.Customer
import com.example.catalog.customer.CustomerOrder
import com.example.catalog.customer.CustomerOrderRepository
import com.example.catalog.customer.CustomerRepository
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
class StatementControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val customerRepository: CustomerRepository,
    @Autowired val customerOrderRepository: CustomerOrderRepository,
    @Autowired val orderRepository: OrderRepository,
) {

    private fun orderFor(customer: Customer, amountWon: Long): Order {
        val order = orderRepository.save(Order(1L, 1, amountWon, Instant.parse("2026-03-01T00:00:00Z")))
        customerOrderRepository.save(CustomerOrder(customer.id!!, order.id!!))
        return order
    }

    @Test
    fun statementListsEachOrderTotal() {
        val customer = customerRepository.save(Customer("Mina", "mina@statement.example"))
        val first = orderFor(customer, 1_234_000)
        val second = orderFor(customer, 800)

        mvc.perform(get("/customers/${customer.id}/statement"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.customerId").value(customer.id!!))
            .andExpect(jsonPath("$.lines.length()").value(2))
            .andExpect(jsonPath("$.lines[0].orderId").value(first.id!!))
            .andExpect(jsonPath("$.lines[0].total").value("1,234,000"))
            .andExpect(jsonPath("$.lines[1].orderId").value(second.id!!))
            .andExpect(jsonPath("$.lines[1].total").value("800"))
    }

    @Test
    fun customerWithoutOrdersHasNoLines() {
        val customer = customerRepository.save(Customer("Joon", "joon@statement.example"))

        mvc.perform(get("/customers/${customer.id}/statement"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.lines.length()").value(0))
    }

    @Test
    fun missingCustomerIs404() {
        mvc.perform(get("/customers/999999/statement")).andExpect(status().isNotFound)
    }
}
