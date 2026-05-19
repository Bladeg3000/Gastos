package com.expense.app.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

enum class AppCurrency(val code: String, val symbol: String, val locale: Locale) {
    USD("USD", "$", Locale.US),
    EUR("EUR", "\u20AC", Locale.GERMANY),
    ARS("ARS", "$", Locale("es", "AR"));

    fun format(amount: Double): String {
        val nf = NumberFormat.getCurrencyInstance(locale)
        nf.currency = Currency.getInstance(code)
        return nf.format(amount)
    }

    companion object {
        fun fromCode(code: String): AppCurrency {
            return entries.firstOrNull { it.code == code } ?: EUR
        }
    }
}
