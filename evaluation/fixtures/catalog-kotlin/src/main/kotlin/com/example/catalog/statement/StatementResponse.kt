package com.example.catalog.statement

data class StatementResponse(val customerId: Long, val lines: List<StatementLine>)
