package com.example.catalog.order

import com.example.catalog.item.Item
import com.example.catalog.item.ItemRepository
import java.time.Instant
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrderControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val orderRepository: OrderRepository,
    @Autowired val itemRepository: ItemRepository,
) {

    @Test
    fun placeOrderPricesFromTheItem() {
        val item = itemRepository.save(Item("Notebook", 1_500))

        mvc.perform(
            post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"itemId":${item.id},"quantity":3,"customerZone":"Asia/Seoul"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.itemId").value(item.id!!))
            .andExpect(jsonPath("$.quantity").value(3))
            .andExpect(jsonPath("$.amountWon").value(4_500))
    }

    @Test
    fun placeOrderForMissingItemIs404() {
        mvc.perform(
            post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"itemId":999999,"quantity":1}"""),
        ).andExpect(status().isNotFound)
    }

    @Test
    fun placeOrderWithoutQuantityIs400() {
        val item = itemRepository.save(Item("Stapler", 3_000))

        mvc.perform(
            post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"itemId":${item.id},"quantity":0}"""),
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun getReturnsOrder() {
        val saved = orderRepository.save(Order(7L, 3, 4_500, Instant.parse("2026-03-01T15:30:00Z")))

        mvc.perform(get("/orders/${saved.id}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.itemId").value(7))
            .andExpect(jsonPath("$.quantity").value(3))
            .andExpect(jsonPath("$.amountWon").value(4_500))
            .andExpect(jsonPath("$.createdAt").value("2026-03-01T15:30:00Z"))
    }

    @Test
    fun getMissingOrderIs404() {
        mvc.perform(get("/orders/999999")).andExpect(status().isNotFound)
    }
}
