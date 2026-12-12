package com.example.catalog.common.money

import java.util.Locale

object MoneyFormatter {
    fun format(amountWon: Long): String = String.format(Locale.US, "%,d", amountWon)
}

fun Long.toWon(): String = MoneyFormatter.format(this)
