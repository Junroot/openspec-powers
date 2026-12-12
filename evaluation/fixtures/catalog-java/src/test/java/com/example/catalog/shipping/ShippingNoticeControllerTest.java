package com.example.catalog.shipping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ShippingNoticeControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ShippingNoticeRepository noticeRepository;

    @Autowired
    ShippingReminderService reminderService;

    @Autowired
    DeliveryWindowCalculator windowCalculator;

    @Test
    void registerAndReadBack() throws Exception {
        mvc.perform(post("/shipping/notices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":401,\"carrier\":\"EXPRESS\",\"customerZone\":\"Asia/Seoul\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carrier").value("EXPRESS"));

        mvc.perform(get("/shipping/notices/401"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(401))
                .andExpect(jsonPath("$.window.earliest").isString());
    }

    @Test
    void shippedAtIsShownInCustomerZone() throws Exception {
        noticeRepository.save(new ShippingNotice(402L, "GROUND", Instant.parse("2026-03-01T15:30:00Z"), "Asia/Seoul"));

        mvc.perform(get("/shipping/notices/402"))
                .andExpect(jsonPath("$.shippedAt").value("2026-03-02 00:30"))
                .andExpect(jsonPath("$.window.earliest").value("2026-03-05 00:30"))
                .andExpect(jsonPath("$.window.latest").value("2026-03-07 00:30"));
    }

    @Test
    void missingZoneFallsBackToUtc() throws Exception {
        noticeRepository.save(new ShippingNotice(403L, "EXPRESS", Instant.parse("2026-03-01T15:30:00Z"), null));

        mvc.perform(get("/shipping/notices/403"))
                .andExpect(jsonPath("$.shippedAt").value("2026-03-01 15:30"))
                .andExpect(jsonPath("$.window.latest").value("2026-03-04 15:30"));
    }

    @Test
    void missingNoticeIs404() throws Exception {
        mvc.perform(get("/shipping/notices/999999")).andExpect(status().isNotFound());
    }

    @Test
    void reminderIsSentOnceForOldNotices() {
        ShippingNotice old = noticeRepository.save(
                new ShippingNotice(404L, "GROUND", Instant.now().minus(5, ChronoUnit.DAYS), "UTC"));

        reminderService.sendDue();

        assertThat(noticeRepository.findById(old.getId()).orElseThrow().getReminderSentAt()).isNotNull();
        assertThat(reminderService.sendDue()).isZero();
    }
}
