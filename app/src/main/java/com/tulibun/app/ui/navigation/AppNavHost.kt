package com.tulibun.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tulibun.app.R
import com.tulibun.app.TulibunApp
import com.tulibun.app.domain.model.Transaction
import com.tulibun.app.ui.addtransaction.AddTransactionScreen
import com.tulibun.app.ui.addtransaction.AddTransactionViewModelFactory
import com.tulibun.app.ui.budget.BudgetScreen
import com.tulibun.app.ui.budget.BudgetViewModelFactory
import com.tulibun.app.ui.components.BottomNavBar
import com.tulibun.app.ui.history.HistoryScreen
import com.tulibun.app.ui.history.HistoryViewModelFactory
import com.tulibun.app.ui.home.HomeScreen
import com.tulibun.app.ui.home.HomeViewModelFactory
import com.tulibun.app.ui.settings.SettingsScreen
import com.tulibun.app.ui.settings.CategoryManageScreen
import com.tulibun.app.ui.settings.SettingsViewModelFactory
import com.tulibun.app.ui.stats.StatsScreen
import com.tulibun.app.ui.stats.StatsViewModelFactory
import com.tulibun.app.ui.theme.ScreenTop
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException

@Composable
fun AppNavHost(openAddRequest: Int = 0) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as TulibunApp
    val container = app.container
    val viewedMonth: ViewedMonth = viewModel()
    val settingsFactory = SettingsViewModelFactory(container.settingsStore, container.categoryRepository, container.backupRepository, container.reminderScheduler)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: Routes.HOME
    LaunchedEffect(openAddRequest) {
        if (openAddRequest > 0 && navController.currentDestination?.route?.startsWith(Routes.ADD_TRANSACTION) != true) {
            navController.navigate(Routes.ADD_TRANSACTION) { launchSingleTop = true }
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            BottomNavBar(
                selectedRoute = when {
                    currentRoute.startsWith(Routes.ADD_TRANSACTION) || currentRoute == Routes.HISTORY -> Routes.HOME
                    currentRoute == Routes.CATEGORIES -> Routes.SETTINGS
                    else -> currentRoute
                },
                onNavigate = navController::navigateToTab,
                onAdd = { navController.navigate(Routes.ADD_TRANSACTION) { launchSingleTop = true } },
            )
        },
        containerColor = ScreenTop,
    ) { padding ->
        NavHost(navController = navController, startDestination = Routes.HOME, modifier = Modifier.padding(padding)) {
            composable(Routes.HOME) {
                HomeScreen(
                    factory = HomeViewModelFactory(container.transactionRepository, container.categoryRepository, container.budgetRepository, viewedMonth),
                    onAdd = { navController.navigate(Routes.ADD_TRANSACTION) { launchSingleTop = true } },
                    onOpenHistory = { navController.navigate(Routes.HISTORY) },
                    onOpenBudget = { navController.navigateToTab(Routes.BUDGET) },
                )
            }
            composable(Routes.STATS) {
                StatsScreen(StatsViewModelFactory(container.transactionRepository, container.categoryRepository, viewedMonth))
            }
            composable(
                route = "${Routes.ADD_TRANSACTION}?transactionId={transactionId}",
                arguments = listOf(navArgument("transactionId") { type = NavType.StringType; nullable = true; defaultValue = null }),
            ) { entry ->
                val transactionId = entry.arguments?.getString("transactionId")?.toLongOrNull()?.takeIf { it > 0L }
                AddTransactionScreen(
                    factory = AddTransactionViewModelFactory(container.transactionRepository, container.categoryRepository, transactionId),
                    onBack = { navController.popBackStack() },
                    onSaved = { current, previous ->
                        navController.popBackStack()
                        scope.launch { showSaveUndo(snackbarHostState, context.getString(R.string.action_saved), context.getString(R.string.action_undo), current, previous, container.transactionRepository) }
                    },
                    onDeleted = { deleted ->
                        navController.popBackStack()
                        scope.launch { showDeleteUndo(snackbarHostState, context.getString(R.string.action_deleted), context.getString(R.string.action_undo), deleted, container.transactionRepository) }
                    },
                    onError = { stringId -> scope.launch { snackbarHostState.showSnackbar(context.getString(stringId)) } },
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(
                    factory = HistoryViewModelFactory(container.transactionRepository, container.categoryRepository, viewedMonth),
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate("${Routes.ADD_TRANSACTION}?transactionId=$id") },
                    onDelete = { transaction ->
                        scope.launch {
                            try {
                                if (container.transactionRepository.delete(transaction.id)) {
                                    showDeleteUndo(snackbarHostState, context.getString(R.string.action_deleted), context.getString(R.string.action_undo), transaction, container.transactionRepository)
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                snackbarHostState.showSnackbar(context.getString(R.string.add_error_save))
                            }
                        }
                    },
                )
            }
            composable(Routes.BUDGET) {
                BudgetScreen(BudgetViewModelFactory(container.budgetRepository, container.transactionRepository, container.categoryRepository, viewedMonth))
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(settingsFactory) { navController.navigate(Routes.CATEGORIES) { launchSingleTop = true } }
            }
            composable(Routes.CATEGORIES) {
                CategoryManageScreen(settingsFactory, onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun NavHostController.navigateToTab(route: String) {
    if (route !in Routes.tabs) return

    // Temporary screens must never be saved as a tab's restorable state.
    while (currentDestination?.route !in Routes.tabs) {
        if (!popBackStack()) return
    }
    if (currentDestination?.route == route) return

    if (route == Routes.HOME) {
        popBackStack(Routes.HOME, inclusive = false, saveState = true)
    } else {
        navigate(route) {
            launchSingleTop = true
            popUpTo(Routes.HOME) { saveState = true }
            restoreState = true
        }
    }
}

private suspend fun showSaveUndo(
    snackbar: SnackbarHostState,
    message: String,
    undoLabel: String,
    saved: Transaction,
    previous: Transaction?,
    repository: com.tulibun.app.data.repository.TransactionRepository,
) {
    val result = showTimedUndo(snackbar, message, undoLabel)
    if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
        if (previous == null) repository.delete(saved.id) else repository.update(previous)
    }
}

private suspend fun showDeleteUndo(
    snackbar: SnackbarHostState,
    message: String,
    undoLabel: String,
    deleted: Transaction,
    repository: com.tulibun.app.data.repository.TransactionRepository,
) {
    val result = showTimedUndo(snackbar, message, undoLabel)
    if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) repository.restoreDeleted(deleted)
}

private suspend fun showTimedUndo(snackbar: SnackbarHostState, message: String, undoLabel: String): androidx.compose.material3.SnackbarResult = coroutineScope {
    val timer = launch {
        delay(5_000)
        snackbar.currentSnackbarData?.dismiss()
    }
    try {
        snackbar.showSnackbar(message, undoLabel, withDismissAction = true, duration = SnackbarDuration.Indefinite)
    } finally {
        timer.cancel()
    }
}
