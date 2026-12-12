package com.example.catalog.inventory

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/stock")
class StockController(private val stockService: StockService) {

    @PostMapping("/adjust")
    fun adjust(@RequestBody request: StockAdjustRequest): StockLevelResponse = stockService.adjust(request)

    @GetMapping("/items/{itemId}")
    fun levels(@PathVariable itemId: Long): List<StockLevelResponse> = stockService.levelsFor(itemId)
}
