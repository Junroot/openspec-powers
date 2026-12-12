package com.example.catalog.reporting

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class SalesReportController(private val salesReportService: SalesReportService) {

    @GetMapping("/reports/sales")
    fun sales(): List<SalesLine> = salesReportService.salesByItem()
}
