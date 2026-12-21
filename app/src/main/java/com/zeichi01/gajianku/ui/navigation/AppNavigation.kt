package com.zeichi01.gajianku.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zeichi01.gajianku.data.local.AppDatabase
import com.zeichi01.gajianku.data.local.entity.User
import com.zeichi01.gajianku.domain.AllocationResult
import com.zeichi01.gajianku.ui.screen.CatatanScreen
import com.zeichi01.gajianku.ui.screen.AdvancedFeaturesScreen
import com.zeichi01.gajianku.ui.screen.StatisticsScreen
import com.zeichi01.gajianku.ui.theme.AppThemeMode
import com.zeichi01.gajianku.ui.screen.EmergencyFundScreen
import com.zeichi01.gajianku.ui.screen.HomeScreen
import com.zeichi01.gajianku.ui.screen.IncomeInboxScreen
import com.zeichi01.gajianku.ui.screen.ProfileScreen
import com.zeichi01.gajianku.ui.screen.TargetScreen
import com.zeichi01.gajianku.ui.screen.SettingsScreen
import com.zeichi01.gajianku.ui.screen.TargetHistoryScreen
import com.zeichi01.gajianku.ui.viewmodel.CatatanViewModel
import com.zeichi01.gajianku.ui.viewmodel.IncomeViewModel
import com.zeichi01.gajianku.ui.viewmodel.HomeSummaryViewModel
import com.zeichi01.gajianku.ui.viewmodel.ProfileViewModel
import com.zeichi01.gajianku.ui.viewmodel.TargetViewModel
import com.zeichi01.gajianku.ui.viewmodel.SettingsViewModel
import com.zeichi01.gajianku.ui.viewmodel.StatisticsViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Catatan : Screen("catatan", "Catatan", Icons.Default.List)
    object Target : Screen("target", "Target", Icons.Default.Star)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Emergency : Screen("emergency", "Darurat", Icons.Default.Warning)
    object Settings : Screen("settings", "Pengaturan", Icons.Default.Settings)
    object TargetHistory : Screen("target_history", "Riwayat Target", Icons.Default.History)
    object IncomeInbox : Screen("income_inbox", "Inbox Pemasukan", Icons.Default.List)
    object Advanced : Screen("advanced", "Fitur Lanjutan", Icons.Default.Settings)
    object Statistics : Screen("statistics", "Statistik", Icons.Default.List)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    user: User,
    allocation: AllocationResult?,
    db: AppDatabase,
    onResetAllocation: () -> Unit,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit
) {
    val navController = rememberNavController()
    val statisticsViewModel: StatisticsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return StatisticsViewModel(db) as T
            }
        }
    )
    val statisticsState by statisticsViewModel.state.collectAsStateWithLifecycle()
    val items = listOf(Screen.Home, Screen.Catatan, Screen.Target, Screen.Profile)

    // 1. CatatanViewModel
    val catatanViewModel: CatatanViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return CatatanViewModel(db) as T
            }
        }
    )
    val categories by catatanViewModel.categories.collectAsStateWithLifecycle()
    val expensesThisMonth by catatanViewModel.expensesThisMonth.collectAsStateWithLifecycle()
    val remainingLivingCost by catatanViewModel.remainingLivingCost.collectAsStateWithLifecycle()
    val investmentAvailable by catatanViewModel.investmentAvailable.collectAsStateWithLifecycle()
    val investedThisMonth by catatanViewModel.investedThisMonth.collectAsStateWithLifecycle()

    // 2. TargetViewModel
    val targetViewModel: TargetViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return TargetViewModel(db) as T
            }
        }
    )
    val activeTargets by targetViewModel.activeTargets.collectAsStateWithLifecycle()
    val totalCollected by targetViewModel.totalCollected.collectAsStateWithLifecycle()
    val completedTargets by targetViewModel.completedTargets.collectAsStateWithLifecycle()

    // 3. ProfileViewModel
    val profileViewModel: ProfileViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ProfileViewModel(db) as T
            }
        }
    )
    val emergencyFund by profileViewModel.emergencyFund.collectAsStateWithLifecycle()
    val emergencyHistory by profileViewModel.emergencyHistory.collectAsStateWithLifecycle()

    val incomeViewModel: IncomeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return IncomeViewModel(db) as T
            }
        }
    )
    val incoming by incomeViewModel.incoming.collectAsStateWithLifecycle()
    val incomeMessage by incomeViewModel.message.collectAsStateWithLifecycle()

    val settingsViewModel: SettingsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return SettingsViewModel(db) as T
            }
        }
    )
    val presets by settingsViewModel.presets.collectAsStateWithLifecycle()
    val presetCategories by settingsViewModel.categories.collectAsStateWithLifecycle()

    val homeSummaryViewModel: HomeSummaryViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return HomeSummaryViewModel(db) as T
            }
        }
    )
    val monthlyIncome by homeSummaryViewModel.monthlyIncome.collectAsStateWithLifecycle()
    val mandatorySavingsBalance by homeSummaryViewModel.mandatorySavingsLedgerBalance.collectAsStateWithLifecycle()
    val deficitBalance by homeSummaryViewModel.deficitBalance.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    user = user,
                    allocation = allocation,
                    remainingLivingCost = remainingLivingCost,
                    emergencyBalance = emergencyFund?.currentBalance ?: 0L,
                    targetBalance = activeTargets.sumOf { it.currentAmount },
                    monthlyIncome = monthlyIncome,
                    monthlyExpenses = expensesThisMonth.sumOf { it.amount },
                    mandatorySavingsBalance = mandatorySavingsBalance,
                    deficitBalance = deficitBalance,
                    activeTargetCount = activeTargets.size,
                    pendingIncomeCount = incoming.count { it.status == "PENDING" },
                    onChangePresetClick = onResetAllocation,
                    onOpenIncomeInbox = { navController.navigate(Screen.IncomeInbox.route) }
                )
            }
            composable(Screen.Catatan.route) {
                CatatanScreen(
                    categories = categories,
                    expenses = expensesThisMonth,
                    remainingLivingCost = remainingLivingCost,
                    investmentAvailable = investmentAvailable,
                    investedThisMonth = investedThisMonth,
                    onSaveExpense = { categoryId, amount, note ->
                        catatanViewModel.addExpense(categoryId, amount, note)
                    },
                    onDeleteExpense = { expense ->
                        catatanViewModel.deleteExpense(expense)
                    }
                )
            }
            composable(Screen.Target.route) {
                TargetScreen(
                    targets = activeTargets,
                    totalCollected = totalCollected,
                    onAddTarget = { name, amount, priority ->
                        targetViewModel.addTarget(name, amount, priority)
                    },
                    onDeleteTarget = { target ->
                        targetViewModel.deleteTarget(target)
                    },
                    onReorder = { reorderedTargets ->
                        targetViewModel.updateTargetOrder(reorderedTargets)
                    },
                    onMarkAsBought = { target, actualPrice ->
                        targetViewModel.markAsBought(target, actualPrice)
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    user = user,
                    onNavigateToEmergencyFund = { navController.navigate(Screen.Emergency.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToHistory = { navController.navigate(Screen.TargetHistory.route) },
                    onNavigateToIncomeInbox = { navController.navigate(Screen.IncomeInbox.route) },
                    onNavigateToAdvancedFeatures = { navController.navigate(Screen.Advanced.route) }
                )
            }
            composable(Screen.Advanced.route) {
                AdvancedFeaturesScreen(
                    onOpenStatistics = { navController.navigate(Screen.Statistics.route) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.Statistics.route) {
                StatisticsScreen(
                    state = statisticsState,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.IncomeInbox.route) {
                IncomeInboxScreen(
                    incoming = incoming,
                    message = incomeMessage,
                    onApplyAsSalary = incomeViewModel::applyAsSalary,
                    onApplyAsOther = incomeViewModel::applyAsOtherIncome,
                    onIgnore = incomeViewModel::ignore,
                    onUndo = incomeViewModel::undo,
                    onAddManualIncome = incomeViewModel::addManualIncome,
                    onCorrectParserFailure = incomeViewModel::correctParserFailure,
                    onMessageShown = incomeViewModel::clearMessage,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.Emergency.route) {
                EmergencyFundScreen(
                    emergencyFund = emergencyFund,
                    history = emergencyHistory,
                    onUseFund = { amount, note -> profileViewModel.useEmergencyFund(amount, note) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.TargetHistory.route) {
                TargetHistoryScreen(
                    targets = completedTargets,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    user = user,
                    presets = presets,
                    categories = presetCategories,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onBankChange = settingsViewModel::updateBank,
                    onPaydayChange = settingsViewModel::updatePayday,
                    onActivePresetChange = settingsViewModel::updateActivePreset,
                    onCreatePreset = settingsViewModel::createCustomPreset,
                    onOtherIncomeEmergencyPercentChange =
                        settingsViewModel::updateOtherIncomeEmergencyPercent,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}