package com.example.catalog.item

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
class ItemControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val itemRepository: ItemRepository,
) {

    @Test
    fun createThenRead() {
        mvc.perform(
            post("/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"Desk lamp","priceWon":23000}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Desk lamp"))

        val saved = itemRepository.findAll().single { it.name == "Desk lamp" }
        mvc.perform(get("/items/${saved.id}"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.priceWon").value(23_000))
    }

    @Test
    fun negativePriceIs400() {
        mvc.perform(
            post("/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"Broken","priceWon":-1}"""),
        ).andExpect(status().isBadRequest)
    }

    @Test
    fun listsItemsOfACategory() {
        itemRepository.save(Item("Pencil", 500, categoryId = 61L))
        itemRepository.save(Item("Eraser", 300, categoryId = 61L))
        itemRepository.save(Item("Ruler", 700, categoryId = 62L))

        mvc.perform(get("/items").param("categoryId", "61"))
            .andExpect(jsonPath("$.length()").value(2))
    }

    @Test
    fun missingItemIs404() {
        mvc.perform(get("/items/999999")).andExpect(status().isNotFound)
    }
}
