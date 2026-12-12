package com.example.catalog.reporting.legacy

import com.example.catalog.order.OrderRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class LegacyReportController(private val orderRepository: OrderRepository) {

    private val report = LegacyOrderReport()

    @GetMapping("/reports/legacy/orders", produces = ["text/plain"])
    fun orders(): String = report.render(orderRepository.findAll())
}
