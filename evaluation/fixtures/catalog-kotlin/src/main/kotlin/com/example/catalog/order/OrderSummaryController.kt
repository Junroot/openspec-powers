package com.example.catalog.order

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class OrderSummaryController(private val summaryService: OrderSummaryService) {

    @GetMapping("/orders/summary")
    fun summary(): OrderSummary = summaryService.summarize()
}
