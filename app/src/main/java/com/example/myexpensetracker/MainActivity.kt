package com.example.myexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.myexpensetracker.ui.theme.MyExpenseTrackerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyExpenseTrackerTheme {
                ExpenseTrackerApp()
            }
        }
    }
}

@Composable
fun ExpenseTrackerApp() {
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    val expenses = remember {
        mutableStateListOf<Expense>().apply {
            addAll(sampleExpenses)
        }
    }

    val backStack = rememberNavBackStack(AppRoute.Dashboard)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            } else {
                activity?.finish()
            }
        },
        transitionSpec = {
            slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }) togetherWith
                slideOutHorizontally(targetOffsetX = { fullWidth -> -fullWidth / 4 })
        },
        popTransitionSpec = {
            slideInHorizontally(initialOffsetX = { fullWidth -> -fullWidth / 4 }) togetherWith
                slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth })
        },
        predictivePopTransitionSpec = {
            slideInHorizontally(initialOffsetX = { fullWidth -> -fullWidth / 4 }) togetherWith
                slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth })
        },
        entryProvider = entryProvider {
            entry<AppRoute.Dashboard> {
                DashboardScreen(
                    expenses = expenses,
                    snackbarHostState = snackbarHostState,
                    onExpenseClick = { expense ->
                        backStack.add(AppRoute.ExpenseDetail(expense.id))
                    },
                    onAddClick = {
                        backStack.add(AppRoute.ExpenseForm(expenseId = null))
                    },
                    onDeleteExpense = { deletedExpense ->
                        val removedIndex = expenses.indexOf(deletedExpense)
                        if (removedIndex >= 0) {
                            expenses.removeAt(removedIndex)
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = context.getString(R.string.expense_deleted),
                                    actionLabel = context.getString(R.string.undo),
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    val restoreIndex = removedIndex.coerceIn(0, expenses.size)
                                    expenses.add(restoreIndex, deletedExpense)
                                }
                            }
                        }
                    }
                )
            }

            entry<AppRoute.ExpenseDetail> { key ->
                val expense = expenses.find { it.id == key.expenseId }
                ExpenseDetailScreen(
                    expense = expense,
                    onBack = { backStack.removeLastOrNull() },
                    onEditClick = { expenseId ->
                        backStack.add(AppRoute.ExpenseForm(expenseId = expenseId))
                    },
                    onDeleteConfirm = { targetExpense ->
                        expenses.remove(targetExpense)
                        backStack.removeLastOrNull()
                    }
                )
            }

            entry<AppRoute.ExpenseForm> { key ->
                val existingExpense = key.expenseId?.let { id ->
                    expenses.find { it.id == id }
                }
                ExpenseFormScreen(
                    isEditRequest = key.expenseId != null,
                    existingExpense = existingExpense,
                    onBack = { backStack.removeLastOrNull() },
                    onSave = { savedExpense ->
                        val existingIndex = expenses.indexOfFirst { it.id == savedExpense.id }
                        if (existingIndex >= 0) {
                            expenses[existingIndex] = savedExpense
                        } else {
                            expenses.add(0, savedExpense)
                        }
                        backStack.removeLastOrNull()
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = context.getString(R.string.expense_saved)
                            )
                        }
                    }
                )
            }
        }
    )
}
