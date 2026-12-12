package com.example.catalog.shipping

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

@SpringBootTest
@AutoConfigureMockMvc
class ShippingNoticeControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val noticeRepository: ShippingNoticeRepository,
) {

    @Test
    fun registerAndReadBack() {
        mvc.perform(
            post("/shipping/notices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"orderId":401,"carrier":"EXPRESS","customerZone":"Asia/Seoul"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.carrier").value("EXPRESS"))

        mvc.perform(get("/shipping/notices/401"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.orderId").value(401))
            .andExpect(jsonPath("$.window.earliest").isString)
    }

    @Test
    fun shippedAtIsShownInCustomerZone() {
        noticeRepository.save(ShippingNotice(402L, "GROUND", Instant.parse("2026-03-01T15:30:00Z"), "Asia/Seoul"))

        mvc.perform(get("/shipping/notices/402"))
            .andExpect(jsonPath("$.shippedAt").value("2026-03-02 00:30"))
            .andExpect(jsonPath("$.window.earliest").value("2026-03-05 00:30"))
            .andExpect(jsonPath("$.window.latest").value("2026-03-07 00:30"))
    }

    @Test
    fun missingZoneFallsBackToUtc() {
        noticeRepository.save(ShippingNotice(403L, "EXPRESS", Instant.parse("2026-03-01T15:30:00Z")))

        mvc.perform(get("/shipping/notices/403"))
            .andExpect(jsonPath("$.shippedAt").value("2026-03-01 15:30"))
            .andExpect(jsonPath("$.window.latest").value("2026-03-04 15:30"))
    }

    @Test
    fun missingNoticeIs404() {
        mvc.perform(get("/shipping/notices/999999")).andExpect(status().isNotFound)
    }
}
