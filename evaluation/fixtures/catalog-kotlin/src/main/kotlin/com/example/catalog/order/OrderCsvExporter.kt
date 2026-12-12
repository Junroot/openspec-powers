package com.example.catalog.order

import com.example.catalog.common.money.MoneyFormatter
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class OrderCsvExporter(private val orderRepository: OrderRepository) {

    @GetMapping("/orders/export.csv", produces = ["text/csv"])
    fun export(): String = buildString {
        append("id,item_id,quantity,amount_won\n")
        for (order in orderRepository.findAll()) {
            append("${order.id},${order.itemId},${order.quantity},${MoneyFormatter.format(order.amountWon)}\n")
        }
    }
}
