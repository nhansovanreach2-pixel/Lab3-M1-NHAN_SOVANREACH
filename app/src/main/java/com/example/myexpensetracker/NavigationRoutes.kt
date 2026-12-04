package com.example.myexpensetracker

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface AppRoute : NavKey {
    @Serializable
    data object Dashboard : AppRoute

    @Serializable
    data class ExpenseDetail(val expenseId: String) : AppRoute

    @Serializable
    data class ExpenseForm(val expenseId: String? = null) : AppRoute
}
