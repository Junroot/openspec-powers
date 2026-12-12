package com.example.catalog.pricing

import com.example.catalog.item.Item
import com.example.catalog.item.ItemRepository
import org.assertj.core.api.Assertions.assertThat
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
class PricingTest(
    @Autowired val mvc: MockMvc,
    @Autowired val itemRepository: ItemRepository,
    @Autowired val quoteCalculator: QuoteCalculator,
) {

    @Test
    fun tiersFollowQuantity() {
        assertThat(VolumeTier.forQuantity(1)).isEqualTo(VolumeTier.RETAIL)
        assertThat(VolumeTier.forQuantity(10)).isEqualTo(VolumeTier.TRADE)
        assertThat(VolumeTier.forQuantity(100)).isEqualTo(VolumeTier.BULK)
    }

    @Test
    fun calculatorAppliesTheTierDiscount() {
        assertThat(quoteCalculator.totalWon(2_000, 10, VolumeTier.TRADE)).isEqualTo(19_000)
    }

    @Test
    fun quoteUsesTheItemPrice() {
        val item = itemRepository.save(Item("Marker", 2_000))

        mvc.perform(get("/quotes").param("itemId", item.id.toString()).param("quantity", "100"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.discountPercent").value(10))
            .andExpect(jsonPath("$.totalWon").value(180_000))
    }

    @Test
    fun quoteForMissingItemIs404() {
        mvc.perform(get("/quotes").param("itemId", "999999").param("quantity", "1"))
            .andExpect(status().isNotFound)
    }
}
