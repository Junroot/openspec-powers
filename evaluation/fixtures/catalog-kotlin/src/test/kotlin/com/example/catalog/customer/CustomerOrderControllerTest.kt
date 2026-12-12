package com.example.catalog.customer

import com.example.catalog.order.Order
import com.example.catalog.order.OrderRepository
import java.time.Instant
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerOrderControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val customerRepository: CustomerRepository,
    @Autowired val customerOrderRepository: CustomerOrderRepository,
    @Autowired val orderRepository: OrderRepository,
) {

    @Test
    fun attachingTwiceKeepsOneLink() {
        val customer = customerRepository.save(Customer("Dae", "dae@orders.example"))
        val order = orderRepository.save(Order(1L, 1, 900, Instant.parse("2026-03-01T00:00:00Z")))

        repeat(2) {
            mvc.perform(put("/customers/${customer.id}/orders/${order.id}"))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.orderId").value(order.id!!))
        }

        assertThat(customerOrderRepository.findByCustomerId(customer.id!!)).hasSize(1)
    }

    @Test
    fun unknownOrderIs404() {
        val customer = customerRepository.save(Customer("Hye", "hye@orders.example"))

        mvc.perform(put("/customers/${customer.id}/orders/999999")).andExpect(status().isNotFound)
    }
}
