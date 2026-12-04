package com.example.myexpensetracker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

class ExpenseFormState(existingExpense: Expense?) {
    private val initialAmount = existingExpense?.let {
        if (it.amount % 1.0 == 0.0) it.amount.toLong().toString() else it.amount.toString()
    } ?: ""
    private val initialCurrency = if (existingExpense?.currency.equals("USD", ignoreCase = true)) {
        CurrencyType.USD
    } else {
        CurrencyType.KHR
    }
    private val initialCategory = ExpenseCategory.fromString(existingExpense?.category)
    private val initialDate = existingExpense?.date ?: LocalDate.now()
    private val initialRemark = existingExpense?.remark ?: ""

    val existingId: String? = existingExpense?.id
    val isEditMode: Boolean = existingExpense != null

    var amountText by mutableStateOf(initialAmount)
        private set
    var amountTouched by mutableStateOf(false)
        private set

    var currency by mutableStateOf(initialCurrency)
        private set

    var category by mutableStateOf<ExpenseCategory?>(initialCategory)
        private set
    var categoryTouched by mutableStateOf(false)
        private set

    var date by mutableStateOf(initialDate)
        private set

    var remark by mutableStateOf(initialRemark)
        private set
    var remarkTouched by mutableStateOf(false)
        private set

    val parsedAmount: Double?
        get() = amountText.toDoubleOrNull()

    val isAmountValid: Boolean
        get() = (parsedAmount ?: 0.0) > 0.0

    val isCategoryValid: Boolean
        get() = category != null

    val isRemarkValid: Boolean
        get() = remark.length <= 60

    val isFormValid: Boolean
        get() = isAmountValid && isCategoryValid && isRemarkValid

    val showAmountError: Boolean
        get() = amountTouched && !isAmountValid

    val showCategoryError: Boolean
        get() = categoryTouched && !isCategoryValid

    val showRemarkError: Boolean
        get() = remarkTouched && !isRemarkValid

    val hasChanges: Boolean
        get() = amountText != initialAmount ||
            currency != initialCurrency ||
            category != initialCategory ||
            date != initialDate ||
            remark != initialRemark

    fun onAmountChange(newValue: String) {
        if (newValue.count { it == '.' } <= 1 && newValue.all { it.isDigit() || it == '.' }) {
            amountText = newValue
            amountTouched = true
        }
    }

    fun onCurrencyChange(newCurrency: CurrencyType) {
        currency = newCurrency
    }

    fun onCategoryChange(newCategory: ExpenseCategory) {
        category = newCategory
        categoryTouched = true
    }

    fun onDateFromMillis(millis: Long) {
        date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
    }

    fun dateToUtcMillis(): Long {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    fun onRemarkChange(newRemark: String) {
        remark = newRemark
        remarkTouched = true
    }

    fun toExpense(): Expense {
        return Expense(
            id = existingId ?: UUID.randomUUID().toString(),
            amount = parsedAmount ?: 0.0,
            currency = currency.code,
            category = category!!.labelEn,
            date = date,
            remark = remark.trim().ifEmpty { null }
        )
    }
}

@Composable
fun rememberExpenseFormState(existingExpense: Expense?): ExpenseFormState {
    return remember(existingExpense?.id) {
        ExpenseFormState(existingExpense)
    }
}
