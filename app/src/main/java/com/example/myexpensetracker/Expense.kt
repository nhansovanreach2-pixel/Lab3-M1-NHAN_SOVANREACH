package com.example.myexpensetracker

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

// Fixed conversion rate: 1 USD = 4,000 KHR (Part 5)
const val USD_TO_KHR_RATE = 4000.0

enum class CurrencyType(val code: String) {
    KHR("KHR"),
    USD("USD")
}

enum class ExpenseCategory(val labelEn: String, val labelKm: String) {
    FOOD("Food", "អាហារ"),
    TRANSPORT("Transport", "ការធ្វើដំណើរ"),
    SHOPPING("Shopping", "ទិញទំនិញ"),
    BILLS("Bills", "វិក្កយបត្រ"),
    OTHER("Other", "ផ្សេងៗ");

    fun bilingualLabel(): String = "$labelEn / $labelKm"

    companion object {
        fun fromString(value: String?): ExpenseCategory? {
            if (value.isNullOrBlank()) return null
            return entries.find {
                it.name.equals(value, ignoreCase = true) ||
                    it.labelEn.equals(value, ignoreCase = true)
            }
        }
    }
}

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val currency: String,
    val category: String,
    val date: LocalDate,
    val remark: String? = null
) {
    fun amountInKhr(): Double {
        return if (currency.equals("USD", ignoreCase = true)) {
            amount * USD_TO_KHR_RATE
        } else {
            amount
        }
    }

    fun formattedDate(): String {
        return date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
    }
}
