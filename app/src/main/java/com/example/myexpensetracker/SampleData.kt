package com.example.myexpensetracker

import java.time.LocalDate
import java.util.UUID

val sampleExpenses = listOf(
    Expense(
        id = UUID.randomUUID().toString(),
        amount = 12.5,
        currency = "USD",
        category = "Food",
        date = LocalDate.of(2026, 11, 1),
        remark = "Lunch at university canteen"
    ),
    Expense(
        id = UUID.randomUUID().toString(),
        amount = 20000.0,
        currency = "KHR",
        category = "Transport",
        date = LocalDate.of(2026, 11, 2),
        remark = "PassApp ride to RUPP"
    ),
    Expense(
        id = UUID.randomUUID().toString(),
        amount = 5.0,
        currency = "USD",
        category = "Shopping",
        date = LocalDate.of(2026, 11, 3),
        remark = "Notebook and pens"
    ),
    Expense(
        id = UUID.randomUUID().toString(),
        amount = 60000.0,
        currency = "KHR",
        category = "Bills",
        date = LocalDate.of(2026, 11, 4),
        remark = "Monthly internet top-up"
    )
)
