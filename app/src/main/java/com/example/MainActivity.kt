package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.DaySlot
import com.example.ui.StrideViewModel
import com.example.ui.components.AtmosphericBackground
import com.example.ui.screens.BaselineSetupSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutPlayerScreen
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.ModalDarkCard
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.Stride200Theme
import java.io.BufferedReader
import java.io.InputStreamReader

const val ROUTE_TODAY = "today"
const val ROUTE_WORKOUT = "workout"
const val ROUTE_PROGRESS = "progress"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Stride200Theme {
                Stride200App()
            }
        }
    }
}

@Composable
fun Stride200App(
    viewModel: StrideViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var activeTabRoute by rememberSaveable { mutableStateOf(ROUTE_TODAY) }
    var inspectedDaySlot by remember { mutableStateOf<DaySlot?>(null) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        viewModel.onHealthPermissionsResult(granted)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshHealthConnect()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        pendingExportJson = null
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to write file")
            }.onSuccess {
                viewModel.showStatus("Backup exported")
            }.onFailure { err ->
                viewModel.showStatus("Export failed: ${err.message ?: "Error"}")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
                } ?: error("Unable to read file")
            }.onSuccess { rawJson ->
                viewModel.restoreFromBackupJson(rawJson)
            }.onFailure { err ->
                viewModel.showStatus("Import failed: ${err.message ?: "Error"}")
            }
        }
    }

    AtmosphericBackground(
        hourOfDay = uiState.today.hourOfDay,
        isRestDay = !uiState.isWorkoutDay
    ) {
        val activeWorkout = uiState.playerState
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AmberGlow)
                }
            }

            activeWorkout != null -> {
                WorkoutPlayerScreen(
                    playerState = activeWorkout,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onToggleSoundCue = viewModel::toggleSoundCue,
                    onNextStep = viewModel::nextStep,
                    onPreviousStep = viewModel::previousStep,
                    onAddSeconds = viewModel::addSecondsToStep,
                    onIncrementLap = viewModel::incrementLap,
                    onDecrementLap = viewModel::decrementLap,
                    onFinishToSummary = viewModel::finishWorkoutToSummary,
                    onSaveAndClose = viewModel::saveAndCloseWorkout,
                    onDiscardAndClose = viewModel::discardWorkoutPlayer
                )
            }

            uiState.showBaselineSheet && uiState.profile != null -> {
                uiState.profile?.let { profile ->
                    BaselineSetupSheet(
                        profile = profile,
                        resetMode = uiState.baselineSheetResetMode,
                        onDismiss = viewModel::dismissBaselineSheet,
                        onSave = viewModel::saveBaseline
                    )
                }
            }

            else -> {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: activeTabRoute

                LaunchedEffect(currentRoute) {
                    activeTabRoute = currentRoute
                }

                LaunchedEffect(uiState.statusBannerMessage) {
                    val msg = uiState.statusBannerMessage
                    if (msg != null) {
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearStatusMessage()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = ModalDarkCard,
                                contentColor = FrostWhite
                            )
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color(0xCC090D16),
                            contentColor = FrostWhite,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            val itemColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AmberGlow,
                                selectedTextColor = FrostWhite,
                                indicatorColor = AmberGlow.copy(alpha = 0.18f),
                                unselectedIconColor = SoftSlate,
                                unselectedTextColor = SoftSlate
                            )
                            NavigationBarItem(
                                selected = currentRoute == ROUTE_TODAY,
                                onClick = {
                                    activeTabRoute = ROUTE_TODAY
                                    navController.navigate(ROUTE_TODAY) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == ROUTE_TODAY) Icons.Rounded.WbTwilight else Icons.Outlined.WbTwilight,
                                        contentDescription = stringResource(R.string.nav_today)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_today)) },
                                colors = itemColors,
                                modifier = Modifier.testTag("nav_today")
                            )
                            NavigationBarItem(
                                selected = currentRoute == ROUTE_WORKOUT,
                                onClick = {
                                    activeTabRoute = ROUTE_WORKOUT
                                    navController.navigate(ROUTE_WORKOUT) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == ROUTE_WORKOUT) {
                                            Icons.AutoMirrored.Rounded.DirectionsRun
                                        } else {
                                            Icons.AutoMirrored.Outlined.DirectionsRun
                                        },
                                        contentDescription = stringResource(R.string.nav_workout)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_workout)) },
                                colors = itemColors,
                                modifier = Modifier.testTag("nav_workout")
                            )
                            NavigationBarItem(
                                selected = currentRoute == ROUTE_PROGRESS,
                                onClick = {
                                    activeTabRoute = ROUTE_PROGRESS
                                    navController.navigate(ROUTE_PROGRESS) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (currentRoute == ROUTE_PROGRESS) Icons.Rounded.ShowChart else Icons.Outlined.ShowChart,
                                        contentDescription = stringResource(R.string.nav_progress)
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_progress)) },
                                colors = itemColors,
                                modifier = Modifier.testTag("nav_progress")
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = activeTabRoute,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(ROUTE_TODAY) {
                            DashboardScreen(
                                uiState = uiState,
                                contentPadding = innerPadding,
                                onStartWorkout = { plan -> viewModel.startWorkout(plan) },
                                onOpenBaselineSheet = { resetMode -> viewModel.openBaselineSheet(resetMode) },
                                onInspectSplitDay = { day ->
                                    inspectedDaySlot = day
                                    activeTabRoute = ROUTE_WORKOUT
                                    navController.navigate(ROUTE_WORKOUT) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenProgress = {
                                    activeTabRoute = ROUTE_PROGRESS
                                    navController.navigate(ROUTE_PROGRESS) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onRequestHealthPermissions = {
                                    healthPermissionLauncher.launch(viewModel.healthConnectManager.requiredPermissions)
                                },
                                onRefreshHealthConnect = viewModel::refreshHealthConnect,
                                onOpenManualActivityDialog = viewModel::openActivityDialog,
                                onDismissManualActivityDialog = viewModel::dismissActivityDialog,
                                onSaveManualActivity = viewModel::saveManualActivity
                            )
                        }

                        composable(ROUTE_WORKOUT) {
                            PlanScreen(
                                uiState = uiState,
                                initialSelectedDay = inspectedDaySlot,
                                contentPadding = innerPadding,
                                onStartWorkout = { plan -> viewModel.startWorkout(plan) }
                            )
                        }

                        composable(ROUTE_PROGRESS) {
                            ProgressScreen(
                                uiState = uiState,
                                contentPadding = innerPadding,
                                onOpenWeighInDialog = viewModel::openWeighInDialog,
                                onDismissWeighInDialog = viewModel::dismissWeighInDialog,
                                onLogWeight = viewModel::logWeight,
                                onDeleteWeightLog = viewModel::deleteWeightLog,
                                onExportBackupClick = {
                                    viewModel.generateBackupJson { result ->
                                        result.onSuccess { json ->
                                            pendingExportJson = json
                                            exportLauncher.launch("stride200_backup_${uiState.today.formattedIso()}.json")
                                        }.onFailure { err ->
                                            viewModel.showStatus("Export failed: ${err.message}")
                                        }
                                    }
                                },
                                onImportBackupClick = {
                                    importLauncher.launch(arrayOf("application/json", "text/plain"))
                                },
                                onResetAndPersonalizeClick = {
                                    viewModel.openBaselineSheet(resetMode = true)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
