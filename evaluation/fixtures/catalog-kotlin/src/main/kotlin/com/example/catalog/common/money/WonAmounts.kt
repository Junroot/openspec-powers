package com.example.catalog.common.money

fun Long.toWon(): String = MoneyFormatter.format(this)
