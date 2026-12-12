package com.example.catalog.statement

import com.example.catalog.common.money.toWon
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class StatementController(private val statementService: StatementService) {

    @GetMapping("/customers/{customerId}/statement")
    fun statement(@PathVariable customerId: Long): StatementResponse {
        val lines = statementService.ordersOf(customerId)
            .map { StatementLine(it.id!!, it.amountWon.toWon()) }
        return StatementResponse(customerId, lines)
    }
}
