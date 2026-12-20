package com.zeichi01.gajianku.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.AllocationItem
import com.zeichi01.gajianku.data.local.entity.Category
import com.zeichi01.gajianku.data.local.entity.Expense
import com.zeichi01.gajianku.data.local.entity.SalaryAllocation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatatanViewModelTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun investmentAvailableIsMonthlyAllocationMinusRecordedInvestmentExpenses() = runBlocking {
        val month = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
        val investmentCategory = Category(
            id = 41,
            name = "Investasi",
            isSavingsPocket = false,
            displayOrder = 1
        )
        database.categoryDao().insertAll(listOf(investmentCategory))
        val allocationId = database.allocationDao().insertAllocation(
            SalaryAllocation(month = month, salaryAmount = 4_000_000)
        )
        database.allocationDao().insertItem(
            AllocationItem(
                allocationId = allocationId,
                categoryId = investmentCategory.id,
                amount = 600_000
            )
        )
        database.expenseDao().insert(
            Expense(
                categoryId = investmentCategory.id,
                amount = 150_000,
                note = "Investasi tercatat",
                month = month
            )
        )

        val viewModel = CatatanViewModel(database)
        val viewModelStore = ViewModelStore().apply { put("catatan", viewModel) }
        try {
            val available = withTimeout(5_000) {
                viewModel.investmentAvailable.first { it == 450_000L }
            }
            val spent = withTimeout(5_000) {
                viewModel.investedThisMonth.first { it == 150_000L }
            }

            assertEquals(450_000L, available)
            assertEquals(150_000L, spent)
        } finally {
            viewModelStore.clear()
        }
    }
}
