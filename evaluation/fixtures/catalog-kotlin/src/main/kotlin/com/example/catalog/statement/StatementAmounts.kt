package com.example.catalog.statement

import com.example.catalog.common.money.MoneyFormatter

fun Long.toWon(): String = MoneyFormatter.format(this)
