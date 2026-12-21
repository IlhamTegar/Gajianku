package com.zeichi01.gajianku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.Category
import com.zeichi01.gajianku.data.local.entity.Expense
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MonthSpending(
    val month: String,
    val total: Long,
    val categoryTotals: Map<String, Long>
)

data class StatisticsUiState(
    val months: List<MonthSpending> = emptyList(),
    val categoryTotals: Map<String, Long> = emptyMap()
)

class StatisticsViewModel(db: AppDatabase) : ViewModel() {
    private val now = YearMonth.now()
    private val monthFormat = DateTimeFormatter.ofPattern("yyyy-MM", Locale.ROOT)
    private val startMonth = now.minusMonths(5).format(monthFormat)
    private val endMonth = now.format(monthFormat)

    val state: StateFlow<StatisticsUiState> =
        combine(
            db.expenseDao().getExpensesBetweenMonths(startMonth, endMonth),
            db.categoryDao().getAll()
        ) { expenses, categories ->
            createStatistics(expenses, categories)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsUiState())

    private fun createStatistics(
        expenses: List<Expense>,
        categories: List<Category>
    ): StatisticsUiState {
        val categoryNames = categories.associate { it.id to it.name }
        val categoryTotals = expenses
            .groupBy { categoryNames[it.categoryId] ?: "Lainnya" }
            .mapValues { (_, values) -> values.sumOf(Expense::amount) }
            .toList()
            .sortedByDescending { it.second }
            .toMap()

        val byMonth = expenses.groupBy(Expense::month)
        val months = (0L..5L).map { offset ->
            val month = now.minusMonths(5 - offset).format(monthFormat)
            val currentExpenses = byMonth[month].orEmpty()
            MonthSpending(
                month = month,
                total = currentExpenses.sumOf(Expense::amount),
                categoryTotals = currentExpenses
                    .groupBy { categoryNames[it.categoryId] ?: "Lainnya" }
                    .mapValues { (_, values) -> values.sumOf(Expense::amount) }
            )
        }
        return StatisticsUiState(months, categoryTotals)
    }
}
