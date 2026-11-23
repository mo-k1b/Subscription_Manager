package com.example.submanager.ui.components

import java.text.NumberFormat

object CurrencyFormatter {
    fun format(amount: Double): String {
        return NumberFormat.getCurrencyInstance().format(amount)
    }
}
