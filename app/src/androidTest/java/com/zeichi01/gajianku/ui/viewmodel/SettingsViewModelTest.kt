package com.zeichi01.gajianku.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.Category
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsViewModelTest {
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
    fun createCustomPresetPersistsItemsEvenWithoutAnActiveCategoriesCollector() = runBlocking {
        database.categoryDao().insertAll(
            listOf(
                Category(id = 1, name = "Biaya Hidup", isSavingsPocket = false, displayOrder = 1),
                Category(id = 2, name = "Investasi", isSavingsPocket = false, displayOrder = 2)
            )
        )
        val viewModel = SettingsViewModel(database)
        val store = ViewModelStore().apply { put("settings", viewModel) }
        try {
            viewModel.createCustomPreset(
                name = "Fokus investasi",
                percentages = mapOf(1L to 65f, 2L to 35f)
            )

            val savedPresets = withTimeout(5_000) {
                database.presetDao().getAllPresets().first { presets ->
                    presets.any { it.name == "Fokus investasi" }
                }
            }
            val savedPreset = savedPresets.single { it.name == "Fokus investasi" }
            val items = database.presetDao().getItemsByPresetOnce(savedPreset.id)

            assertFalse(savedPreset.isDefault)
            assertEquals(100f, items.sumOf { it.percentage.toDouble() }.toFloat())
            assertEquals(65f, items.single { it.categoryId == 1L }.percentage)
            assertEquals(35f, items.single { it.categoryId == 2L }.percentage)
        } finally {
            store.clear()
        }
    }
}
