package com.example.catalog.inventory

import org.assertj.core.api.Assertions.assertThat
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
class InventoryTest(
    @Autowired val mvc: MockMvc,
    @Autowired val warehouseRepository: WarehouseRepository,
    @Autowired val stockLevelRepository: StockLevelRepository,
    @Autowired val lowStockService: LowStockService,
) {

    private fun adjust(warehouseId: Long, itemId: Long, delta: Int) =
        mvc.perform(
            post("/stock/adjust")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"warehouseId":$warehouseId,"itemId":$itemId,"delta":$delta}"""),
        )

    @Test
    fun adjustCreatesAndUpdatesALevel() {
        val warehouse = warehouseRepository.save(Warehouse("BUS", "Busan hub", "Busan"))

        adjust(warehouse.id!!, 501L, 20).andExpect(jsonPath("$.quantity").value(20))
        adjust(warehouse.id!!, 501L, -8).andExpect(jsonPath("$.quantity").value(12))

        mvc.perform(get("/stock/items/501"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
    }

    @Test
    fun stockCannotGoNegative() {
        val warehouse = warehouseRepository.save(Warehouse("ULS", "Ulsan depot", "Ulsan"))

        adjust(warehouse.id!!, 502L, -1).andExpect(status().isBadRequest)
    }

    @Test
    fun adjustInUnknownWarehouseIs404() {
        adjust(999999L, 503L, 5).andExpect(status().isNotFound)
    }

    @Test
    fun warehouseCodesAreUnique() {
        val body = """{"code":"INC","name":"Incheon port","city":"Incheon"}"""
        mvc.perform(post("/warehouses").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk)
        mvc.perform(post("/warehouses").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun lowStockScanCountsLevelsBelowTheThreshold() {
        stockLevelRepository.deleteAll()
        stockLevelRepository.save(StockLevel(1L, 601L, 2))
        stockLevelRepository.save(StockLevel(1L, 602L, 40))

        assertThat(lowStockService.scan()).isEqualTo(1)
    }
}
