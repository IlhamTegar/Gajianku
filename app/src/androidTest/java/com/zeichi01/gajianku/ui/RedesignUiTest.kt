package com.zeichi01.gajianku.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.zeichi01.gajianku.data.local.entity.Category
import com.zeichi01.gajianku.data.local.entity.Expense
import com.zeichi01.gajianku.data.local.entity.Preset
import com.zeichi01.gajianku.data.local.entity.SavingsTarget
import com.zeichi01.gajianku.data.local.entity.User
import com.zeichi01.gajianku.ui.screen.CatatanScreen
import com.zeichi01.gajianku.ui.screen.HomeScreen
import com.zeichi01.gajianku.ui.screen.SettingsScreen
import com.zeichi01.gajianku.ui.screen.TargetScreen
import com.zeichi01.gajianku.ui.theme.AppThemeMode
import com.zeichi01.gajianku.ui.theme.GajiankuTheme
import java.text.NumberFormat
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RedesignUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun homeShowsInboxBesideSalaryAndAllocationBeforeTotals() {
        composeRule.setContent {
            GajiankuTheme {
                HomeScreen(
                    user = User(name = "Rina", monthlySalary = 4_000_000, bankName = "Bank"),
                    allocation = null,
                    remainingLivingCost = 0,
                    emergencyBalance = 0,
                    targetBalance = 0,
                    monthlyIncome = 0,
                    monthlyExpenses = 0,
                    mandatorySavingsBalance = 0,
                    deficitBalance = 0,
                    activeTargetCount = 0,
                    pendingIncomeCount = 2,
                    onChangePresetClick = {},
                    onOpenIncomeInbox = {}
                )
            }
        }

        composeRule.onNodeWithText("Keuangan").assertIsDisplayed()
        composeRule.onNodeWithText("Inbox · 2").assertIsDisplayed()
        val salaryTop = composeRule.onNodeWithText("Gaji bulanan").fetchSemanticsNode().boundsInRoot.top
        val allocationTop = composeRule.onNodeWithText("Alokasi bulan ini").fetchSemanticsNode().boundsInRoot.top
        val totalTop = composeRule.onNodeWithText("Total").fetchSemanticsNode().boundsInRoot.top
        assertTrue("Alokasi harus langsung berada setelah gaji dan sebelum total", salaryTop < allocationTop && allocationTop < totalTop)
    }

    @Test
    fun catatanShowsAvailableInvestmentBalanceEvenWhenNothingWasSpent() {
        composeRule.setContent {
            GajiankuTheme {
                CatatanScreen(
                    categories = emptyList(),
                    expenses = emptyList<Expense>(),
                    remainingLivingCost = 1_200_000,
                    investmentAvailable = 500_000,
                    investedThisMonth = 0,
                    onSaveExpense = { _, _, _ -> },
                    onDeleteExpense = {}
                )
            }
        }

        composeRule.onNodeWithText("Dana investasi tersedia").assertIsDisplayed()
        val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }.format(500_000)
        composeRule.onNodeWithText(currency).assertIsDisplayed()
        composeRule.onNodeWithText("Terpakai: Rp0").assertIsDisplayed()
    }

    @Test
    fun targetDialogSavesInputAndPriority() {
        var saved: Triple<String, Long, String>? = null
        composeRule.setContent {
            GajiankuTheme {
                TargetScreen(
                    targets = emptyList(),
                    totalCollected = 0,
                    onAddTarget = { name, amount, priority -> saved = Triple(name, amount, priority) },
                    onDeleteTarget = {},
                    onReorder = {},
                    onMarkAsBought = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithContentDescription("Tambah Target").performClick()
        composeRule.onNodeWithText("Apa yang ingin kamu capai?").assertIsDisplayed()
        composeRule.onNodeWithText("Nama target").performTextInput("Laptop")
        composeRule.onNodeWithText("Dana yang dibutuhkan (Rp)").performTextInput("12500000")
        composeRule.onNodeWithText("Tinggi").performClick()
        composeRule.onNodeWithText("Simpan target").performClick()

        assertEquals(Triple("Laptop", 12_500_000L, "TINGGI"), saved)
    }

    @Test
    fun holdingTargetCardAndDraggingReordersTargets() {
        val initialTargets = listOf(
            SavingsTarget(id = 1, name = "Target Satu", targetAmount = 100, priority = "SEDANG"),
            SavingsTarget(id = 2, name = "Target Dua", targetAmount = 200, priority = "SEDANG")
        )
        var reordered: List<SavingsTarget>? = null
        composeRule.setContent {
            GajiankuTheme {
                TargetScreen(
                    targets = initialTargets,
                    totalCollected = 0,
                    onAddTarget = { _, _, _ -> },
                    onDeleteTarget = {},
                    onReorder = { reordered = it },
                    onMarkAsBought = { _, _ -> }
                )
            }
        }

        val dragDistance = with(composeRule.density) { 220.dp.toPx() }
        composeRule.onNodeWithText("Target Satu").performTouchInput {
            down(center)
            advanceEventTime(600)
            moveBy(Offset(0f, dragDistance), 250)
            up()
        }

        assertEquals(listOf("Target Dua", "Target Satu"), reordered?.map { it.name })
    }

    @Test
    fun settingsThemeMenuReportsP3RSelection() {
        var selectedTheme: AppThemeMode? = null
        composeRule.setContent {
            GajiankuTheme {
                SettingsScreen(
                    user = User(name = "Rina", monthlySalary = 4_000_000, bankName = "Bank"),
                    presets = emptyList(),
                    categories = emptyList(),
                    themeMode = AppThemeMode.DEVICE,
                    onThemeModeChange = { selectedTheme = it },
                    onBankChange = {},
                    onPaydayChange = {},
                    onActivePresetChange = {},
                    onCreatePreset = { _, _ -> },
                    onOtherIncomeEmergencyPercentChange = {},
                    onBackClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Perangkat").performClick()
        composeRule.onNodeWithText("Persona 3 Reload").performClick()

        assertEquals(AppThemeMode.P3R, selectedTheme)
    }

    @Test
    fun settingsCanCreateCustomPresetWithOneHundredPercentAllocation() {
        val categories = listOf(
            Category(id = 1, name = "Orangtua", isSavingsPocket = false, displayOrder = 1),
            Category(id = 2, name = "Biaya Hidup", isSavingsPocket = false, displayOrder = 2),
            Category(id = 3, name = "Tabungan Wajib", isSavingsPocket = true, displayOrder = 3),
            Category(id = 4, name = "Tabungan Darurat", isSavingsPocket = true, displayOrder = 4),
            Category(id = 5, name = "Investasi", isSavingsPocket = false, displayOrder = 5),
            Category(id = 6, name = "Gaya Hidup", isSavingsPocket = false, displayOrder = 6)
        )
        var created: Pair<String, Map<Long, Float>>? = null
        composeRule.setContent {
            GajiankuTheme {
                SettingsScreen(
                    user = User(name = "Rina", monthlySalary = 4_000_000, bankName = "Bank"),
                    presets = listOf(
                        Preset(id = 1, name = "Preset Standar", isDefault = true),
                        Preset(id = 2, name = "Preset Hemat", isDefault = true)
                    ),
                    categories = categories,
                    themeMode = AppThemeMode.DEVICE,
                    onThemeModeChange = {},
                    onBankChange = {},
                    onPaydayChange = {},
                    onActivePresetChange = {},
                    onCreatePreset = { name, percentages -> created = name to percentages },
                    onOtherIncomeEmergencyPercentChange = {},
                    onBackClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Buat preset sendiri").performScrollTo().performClick()
        composeRule.onNodeWithText("Nama preset").performTextInput("Fokus investasi")
        composeRule.onNodeWithText("Simpan preset").performScrollTo()
        composeRule.onNodeWithText("Total: 100%").assertIsDisplayed()
        composeRule.onNodeWithText("Simpan preset").assertIsEnabled()
        composeRule.onNodeWithText("Simpan preset").performClick()

        assertEquals("Fokus investasi", created?.first)
        assertEquals(100f, created?.second?.values?.sum())
    }
}
