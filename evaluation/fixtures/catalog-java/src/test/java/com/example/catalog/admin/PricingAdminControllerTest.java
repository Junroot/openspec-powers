package com.example.catalog.admin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PricingAdminControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void markupReportsUpdatedRows() throws Exception {
        mvc.perform(post("/admin/pricing/markup").param("percent", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updated").isNumber());
    }

    @Test
    void markupOutOfRangeIsRejected() throws Exception {
        mvc.perform(post("/admin/pricing/markup").param("percent", "80"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void statusNamesTheApplication() throws Exception {
        mvc.perform(get("/admin/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application").value("catalog"));
    }
}
