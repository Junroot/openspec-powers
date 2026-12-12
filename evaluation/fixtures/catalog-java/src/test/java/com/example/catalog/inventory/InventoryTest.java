package com.example.catalog.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    WarehouseRepository warehouseRepository;

    @Autowired
    StockLevelRepository stockLevelRepository;

    @Autowired
    StockReconciler reconciler;

    @Test
    void availabilitySumsWarehouses() throws Exception {
        stockLevelRepository.save(new StockLevel(1L, 501L, 10, 2));
        stockLevelRepository.save(new StockLevel(2L, 501L, 5, 1));

        mvc.perform(get("/inventory/stock/501"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.onHand").value(15))
                .andExpect(jsonPath("$.reserved").value(3))
                .andExpect(jsonPath("$.available").value(12));
    }

    @Test
    void adjustRaisesUnitsOnHand() throws Exception {
        mvc.perform(post("/inventory/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"warehouseId\":3,\"itemId\":502,\"delta\":7}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.onHand").value(7));
    }

    @Test
    void warehousesAreListed() throws Exception {
        warehouseRepository.save(new Warehouse("ICN", "Incheon"));

        mvc.perform(get("/inventory/warehouses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.code=='ICN')].name").value("Incheon"));
    }

    @Test
    void reconcilerCapsReservedAtOnHand() {
        Warehouse warehouse = warehouseRepository.save(new Warehouse("PUS", "Busan"));
        StockLevel level = stockLevelRepository.save(new StockLevel(warehouse.getId(), 503L, 4, 9));

        reconciler.reconcile();

        StockLevel fixed = stockLevelRepository.findById(level.getId()).orElseThrow();
        assertThat(fixed.getOnHand()).isEqualTo(4);
        assertThat(fixed.getReserved()).isEqualTo(4);
    }
}
