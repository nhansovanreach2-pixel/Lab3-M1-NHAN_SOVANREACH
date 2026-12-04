package com.example.myexpensetracker

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenses: List<Expense>,
    snackbarHostState: SnackbarHostState,
    onExpenseClick: (Expense) -> Unit,
    onAddClick: () -> Unit,
    onDeleteExpense: (Expense) -> Unit
) {
    // Part 4: Saveable category filter so chosen category persists across rotation
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }

    // Part 4: Plain val for filtered list
    val filteredExpenses = if (selectedFilter == "ALL") {
        expenses
    } else {
        expenses.filter { it.category.equals(selectedFilter, ignoreCase = true) }
    }

    // Part 5: Total in KHR (1 USD = 4,000 KHR), animated in ~500ms; respects system Remove animations
    val targetTotalKhr = filteredExpenses.sumOf { it.amountInKhr() }.toFloat()
    val animatedTotalKhr by animateFloatAsState(
        targetValue = targetTotalKhr,
        animationSpec = tween(durationMillis = 500),
        label = "TotalKhrCounter"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.app_name))
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_expense)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            TotalSection(animatedTotalKhr = animatedTotalKhr)

            // D9 Design Choice: Category Filter Chip Row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == "ALL",
                        onClick = { selectedFilter = "ALL" },
                        label = { Text(stringResource(R.string.all_categories)) }
                    )
                }
                items(ExpenseCategory.entries) { category ->
                    FilterChip(
                        selected = selectedFilter.equals(category.labelEn, ignoreCase = true),
                        onClick = { selectedFilter = category.labelEn },
                        label = { Text(category.bilingualLabel()) }
                    )
                }
            }

            CategorySection(expenses = filteredExpenses)

            Text(
                text = stringResource(R.string.recent_expenses),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Box(modifier = Modifier.weight(1f)) {
                ExpenseList(
                    expenses = filteredExpenses,
                    onExpenseClick = onExpenseClick,
                    onDeleteExpense = onDeleteExpense
                )
            }
        }
    }
}
