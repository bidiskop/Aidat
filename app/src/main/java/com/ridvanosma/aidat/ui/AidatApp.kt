package com.ridvanosma.aidat.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ridvanosma.aidat.ui.navigation.Destination
import com.ridvanosma.aidat.AidatApplication
import com.ridvanosma.aidat.data.backup.BackupManager
import com.ridvanosma.aidat.ui.screens.CreateApartmentScreen
import com.ridvanosma.aidat.ui.screens.DuesScreen
import com.ridvanosma.aidat.ui.screens.ExtraChargesScreen
import com.ridvanosma.aidat.ui.screens.HomeScreen
import com.ridvanosma.aidat.ui.screens.ReportsScreen
import com.ridvanosma.aidat.ui.screens.TransactionsScreen
import com.ridvanosma.aidat.ui.screens.SettingsScreen
import com.ridvanosma.aidat.ui.theme.ThemeMode
import com.ridvanosma.aidat.ui.screens.UnitsScreen

@Composable
fun AidatApp(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    viewModel: AppViewModel = viewModel()
) {
    val apartmentState by viewModel.apartmentState.collectAsStateWithLifecycle()
    val homeState by viewModel.homeUiState.collectAsStateWithLifecycle()
    val duesState by viewModel.duesUiState.collectAsStateWithLifecycle()
    val unitsState by viewModel.unitsUiState.collectAsStateWithLifecycle()
    val allMonthlyDuesState by viewModel.allMonthlyDuesUiState.collectAsStateWithLifecycle()
    val expensesState by viewModel.expensesUiState.collectAsStateWithLifecycle()
    val collectionsState by viewModel.collectionsUiState.collectAsStateWithLifecycle()
    val extraChargesState by viewModel.extraChargesUiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val backupManager = remember(context) {
        val application = context.applicationContext as AidatApplication
        BackupManager(context.applicationContext, application.database)
    }

    if (apartmentState is ApartmentState.Loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val apartment = (apartmentState as ApartmentState.Ready).apartment
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = apartment != null && currentRoute != Destination.CreateApartment.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    Destination.bottomItems.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(Destination.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = {
                                Text(
                                    text = destination.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (apartment == null) {
                Destination.CreateApartment.route
            } else {
                Destination.Home.route
            },
            modifier = Modifier.padding(padding)
        ) {
            composable(Destination.CreateApartment.route) {
                CreateApartmentScreen(
                    onCreate = { name, count, dues, opening ->
                        viewModel.createApartment(name, count, dues, opening) {
                            navController.navigate(Destination.Home.route) {
                                popUpTo(Destination.CreateApartment.route) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable(Destination.Home.route) {
                HomeScreen(
                    state = homeState,
                    duesState = duesState,
                    collections = collectionsState,
                    expenses = expensesState,
                    units = unitsState,
                    onOpenDues = { navController.navigate(Destination.Dues.route) },
                    onOpenTransactions = { navController.navigate(Destination.Transactions.route) },
                    onOpenSettings = { navController.navigate(Destination.Settings.route) }
                )
            }
            composable(Destination.Dues.route) {
                DuesScreen(
                    state = duesState,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onCurrentMonth = viewModel::goToCurrentMonth,
                    onSavePayment = viewModel::setDuePayment,
                    onUndoPayment = viewModel::undoDuePayment
                )
            }
            composable(Destination.Units.route) {
                UnitsScreen(
                    units = unitsState,
                    monthlyDues = allMonthlyDuesState,
                    collections = collectionsState,
                    extraCharges = extraChargesState.charges,
                    extraChargeItems = extraChargesState.items,
                    onUpdateUnit = viewModel::updateUnit
                )
            }
            composable(Destination.Transactions.route) {
                TransactionsScreen(
                    onOpenExtraCharges = { navController.navigate(Destination.ExtraCharges.route) },
                    collections = collectionsState,
                    expenses = expensesState,
                    units = unitsState,
                    onAddCollection = viewModel::addOtherCollection,
                    onUpdateCollection = viewModel::updateCollection,
                    onDeleteCollection = viewModel::deleteCollection,
                    onAddExpense = viewModel::addExpense,
                    onUpdateExpense = viewModel::updateExpense,
                    onDeleteExpense = viewModel::deleteExpense
                )
            }
            composable(Destination.ExtraCharges.route) {
                ExtraChargesScreen(
                    state = extraChargesState,
                    units = unitsState,
                    onCreate = viewModel::createExtraCharge,
                    onSavePayment = viewModel::setExtraChargePayment,
                    onDelete = viewModel::deleteExtraCharge
                )
            }

            composable(Destination.Settings.route) {
                val readyApartment = (apartmentState as? ApartmentState.Ready)?.apartment
                if (readyApartment != null) {
                    SettingsScreen(
                        apartment = readyApartment,
                        currentDuesKurus = duesState.monthlyDuesKurus,
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        onUpdateApartment = viewModel::updateApartmentInfo,
                        onChangeDues = viewModel::changeDuesRate,
                        onExportBackup = backupManager::exportTo,
                        onRestoreBackup = backupManager::restoreFrom
                    )
                }
            }
            composable(Destination.Reports.route) {
                ReportsScreen(
                    homeState = homeState,
                    duesState = duesState,
                    units = unitsState,
                    collections = collectionsState,
                    expenses = expensesState,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onCurrentMonth = viewModel::goToCurrentMonth
                )
            }
        }
    }
}
