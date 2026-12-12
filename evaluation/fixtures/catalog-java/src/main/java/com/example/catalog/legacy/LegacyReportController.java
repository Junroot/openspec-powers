package com.example.catalog.legacy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LegacyReportController {

    private final LegacyReportDates dates = new LegacyReportDates();

    @GetMapping("/legacy/report-date")
    public String reportDate() {
        return dates.today();
    }
}
