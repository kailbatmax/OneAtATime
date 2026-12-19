package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.core.content.ContextCompat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Loop
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CycleTaskEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppLauncherIcon
import com.example.data.preferences.LauncherIconManager
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.preferences.WeekStartDay
import com.example.data.repository.CycleRepository
import com.example.data.repository.HabitCalendarRepository
import com.example.notifications.CycleAlarmScheduler
import com.example.notifications.WeeklySummaryScheduler
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.components.ArchivedItemsDialog
import com.example.ui.components.CreateEditActivitySheet
import com.example.ui.components.CreateEditCycleSheet
import com.example.ui.components.DayQuickToggleSheet
import com.example.ui.components.ExpressiveBackground
import com.example.ui.components.InteractiveTourOverlay
import com.example.ui.components.LocalTourRegistry
import com.example.ui.components.TourTargetRegistry
import com.example.ui.components.defaultGuidedTourSteps
import com.example.ui.components.tourTarget
import com.example.ui.screens.CiclosScreen
import com.example.ui.screens.HoyScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LocalExpressiveStyle
import com.example.ui.theme.OneAtATimeTheme
import com.example.util.DateHelper
import com.example.util.HapticEngine
import com.example.widget.CyclesWidget
import com.example.widget.OneAtATimeWidget
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object RouteHoy

@Serializable
data object RouteCiclos

@Serializable
data object RouteProgreso

@Serializable
data object RouteAjustes

private data class TopLevelDestination(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

const val EXTRA_SHORTCUT_ACTION = "shortcut_action"
const val SHORTCUT_NEW_HABIT = "new_habit"
const val SHORTCUT_NEW_CYCLE = "new_cycle"
const val SHORTCUT_TODAY_NOTE = "today_note"

class MainActivity : ComponentActivity() {
    private val pendingIntentActionState = mutableStateOf<Pair<Int, String?>>(0 to null)
    private var intentSeq = 0

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatchIntent(intent)
    }

    private fun dispatchIntent(intent: Intent?) {
        val shortcut = intent?.getStringExtra(EXTRA_SHORTCUT_ACTION)
        val openTab = intent?.getStringExtra(CycleAlarmScheduler.EXTRA_OPEN_TAB)
        val action = shortcut ?: if (openTab == "ciclos") "open_ciclos" else null
        if (action != null) {
            intentSeq++
            pendingIntentActionState.value = intentSeq to action
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContext = applicationContext
        CycleAlarmScheduler.ensureChannel(appContext)
        WeeklySummaryScheduler.ensureChannel(appContext)
        val database = AppDatabase.getInstance(appContext)
        val repository = HabitCalendarRepository(
            habitDao = database.habitDao(),
            cycleDao = database.cycleDao(),
            onDataChangedForWidget = {
                runCatching { OneAtATimeWidget().updateAll(appContext) }
                runCatching { CyclesWidget().updateAll(appContext) }
            },
        )
        val cycleRepository = CycleRepository(
            cycleDao = database.cycleDao(),
            onCyclesChangedForWidget = {
                runCatching { CyclesWidget().updateAll(appContext) }
            },
        )
        val themePrefs = ThemePreferencesRepository(appContext)
        val openCiclosInitial = intent?.getStringExtra(CycleAlarmScheduler.EXTRA_OPEN_TAB) == "ciclos"
        if (savedInstanceState == null) {
            dispatchIntent(intent)
        }

        setContent {
            val widthSizeClass = calculateWindowSizeClass(this).widthSizeClass
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(
                    repository = repository,
                    themePreferences = themePrefs,
                    cycleRepository = cycleRepository,
                    onScheduleCycleAlarm = { cycle ->
                        CycleAlarmScheduler.scheduleCycleReminder(appContext, cycle)
                    },
                    onCancelCycleAlarm = { cycleId ->
                        CycleAlarmScheduler.cancelCycleReminder(appContext, cycleId)
                    },
                    onClearAllCycleAlarms = { ids ->
                        ids.forEach { CycleAlarmScheduler.cancelCycleReminder(appContext, it) }
                    },
                    onWeeklySummaryToggle = { enabled ->
                        if (enabled) {
                            WeeklySummaryScheduler.schedule(appContext)
                        } else {
                            WeeklySummaryScheduler.cancel(appContext)
                        }
                    },
                    onWidgetPrefsChanged = {
                        runCatching { OneAtATimeWidget().updateAll(appContext) }
                        runCatching { CyclesWidget().updateAll(appContext) }
                    },
                ),
            )
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val pendingIntentAction by pendingIntentActionState
            val baseContext = LocalContext.current
            val baseConfig = LocalConfiguration.current
            val systemDefaultLocale = remember { Locale.getDefault() }

            val targetLocale = remember(uiState.appearance.appLanguage, systemDefaultLocale) {
                when (uiState.appearance.appLanguage) {
                    AppLanguage.SYSTEM -> systemDefaultLocale
                    AppLanguage.ES -> Locale.forLanguageTag("es")
                    AppLanguage.EN -> Locale.forLanguageTag("en")
                }
            }
            val localizedConfig = remember(baseConfig, targetLocale) {
                Configuration(baseConfig).apply { setLocale(targetLocale) }
            }
            val localizedContext: Context = remember(baseContext, localizedConfig, uiState.appearance.appLanguage) {
                if (uiState.appearance.appLanguage == AppLanguage.SYSTEM) {
                    baseContext
                } else {
                    baseContext.createConfigurationContext(localizedConfig)
                }
            }
            LaunchedEffect(targetLocale) {
                Locale.setDefault(targetLocale)
            }

            val isDark = when (uiState.appearance.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfig,
            ) {
                OneAtATimeTheme(
                    darkTheme = isDark,
                    colorStyle = uiState.appearance.colorStyle,
                    customAccentIndex = uiState.appearance.customAccentIndex,
                    pureBlack = uiState.appearance.pureBlack,
                    pureWhiteGlass = uiState.appearance.pureWhiteGlass,
                    outlinesEnabled = uiState.appearance.outlinesEnabled,
                    blurEnabled = uiState.appearance.blurEnabled,
                    backgroundPattern = uiState.appearance.backgroundPattern,
                    patternIntensity = uiState.appearance.patternIntensity,
                    hapticsEnabled = uiState.appearance.hapticsEnabled,
                    uiScale = uiState.appearance.uiScale,
                    cardSkin = uiState.appearance.cardSkin,
                    surfaceOpacity = uiState.appearance.surfaceOpacity,
                ) {
                    ExpressiveBackground {
                        if (!uiState.isLoading) {
                            OneAtATimeRoot(
                                uiState = uiState,
                                widthSizeClass = widthSizeClass,
                                viewModel = mainViewModel,
                                openCiclosInitial = openCiclosInitial,
                                pendingIntentAction = pendingIntentAction,
                                onConsumeIntentAction = {
                                    pendingIntentActionState.value = pendingIntentAction.first to null
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OneAtATimeRoot(
    uiState: MainUiState,
    widthSizeClass: WindowWidthSizeClass,
    viewModel: MainViewModel,
    openCiclosInitial: Boolean = false,
    pendingIntentAction: Pair<Int, String?> = 0 to null,
    onConsumeIntentAction: () -> Unit = {},
) {
    var forceShowOnboarding by remember { mutableStateOf(false) }

    if (!uiState.appearance.hasSeenOnboarding || forceShowOnboarding) {
        OnboardingScreen(
            onFinish = {
                forceShowOnboarding = false
                if (!uiState.appearance.hasSeenOnboarding) {
                    viewModel.setHasSeenOnboarding(true)
                }
            },
        )
        return
    }

    OneAtATimeApp(
        uiState = uiState,
        widthSizeClass = widthSizeClass,
        viewModel = viewModel,
        openCiclosInitial = openCiclosInitial,
        pendingIntentAction = pendingIntentAction,
        onConsumeIntentAction = onConsumeIntentAction,
        onReplayOnboarding = { forceShowOnboarding = true },
    )
}

@Composable
private fun OneAtATimeApp(
    uiState: MainUiState,
    widthSizeClass: WindowWidthSizeClass,
    viewModel: MainViewModel,
    openCiclosInitial: Boolean,
    pendingIntentAction: Pair<Int, String?>,
    onConsumeIntentAction: () -> Unit,
    onReplayOnboarding: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val view = LocalView.current
    val hapticsEnabled = uiState.appearance.hapticsEnabled

    var showCreateEditSheet by remember { mutableStateOf(false) }
    var editingCalendar by remember { mutableStateOf<ActivityCalendarEntity?>(null) }
    var showCreateEditCycleSheet by remember { mutableStateOf(false) }
    var editingCycle by remember { mutableStateOf<CycleTaskEntity?>(null) }
    var selectedDayForSheet by remember { mutableStateOf<Long?>(null) }
    var openTodayNoteRequestId by remember { mutableIntStateOf(0) }
    var showArchivedDialog by remember { mutableStateOf(false) }

    val tourRegistry = remember { TourTargetRegistry() }
    var showGuidedTour by remember { mutableStateOf(false) }
    var tourStepIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(uiState.appearance.hasSeenGuidedTour, uiState.appearance.hasSeenOnboarding) {
        if (uiState.appearance.hasSeenOnboarding && !uiState.appearance.hasSeenGuidedTour && !showGuidedTour) {
            tourStepIndex = 0
            showGuidedTour = true
        }
    }

    val demoNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val sent = CycleAlarmScheduler.showDemoCycleNotification(context)
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (sent) "Notificación de prueba enviada" else "No se pudo enviar el aviso",
                    duration = SnackbarDuration.Short,
                )
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Activa notificaciones para probar el aviso",
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    val triggerDemoNotification: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            demoNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val sent = CycleAlarmScheduler.showDemoCycleNotification(context)
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (sent) "Notificación de prueba enviada" else "Revisa los permisos de notificación",
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    val useRail = widthSizeClass != WindowWidthSizeClass.Compact
    val isExpandedLayout = widthSizeClass == WindowWidthSizeClass.Expanded

    val hoyLabel = stringResource(R.string.nav_habits)
    val ciclosLabel = stringResource(R.string.nav_cycles)
    val progresoLabel = stringResource(R.string.nav_progress)
    val ajustesLabel = stringResource(R.string.nav_settings)
    val destinations = remember(hoyLabel, ciclosLabel, progresoLabel, ajustesLabel) {
        listOf(
            TopLevelDestination(
                route = RouteHoy,
                label = hoyLabel,
                selectedIcon = Icons.Rounded.Today,
                unselectedIcon = Icons.Outlined.Today,
                testTag = "nav_hoy",
            ),
            TopLevelDestination(
                route = RouteCiclos,
                label = ciclosLabel,
                selectedIcon = Icons.Rounded.Loop,
                unselectedIcon = Icons.Outlined.Loop,
                testTag = "nav_ciclos",
            ),
            TopLevelDestination(
                route = RouteProgreso,
                label = progresoLabel,
                selectedIcon = Icons.Rounded.BarChart,
                unselectedIcon = Icons.Outlined.BarChart,
                testTag = "nav_progreso",
            ),
            TopLevelDestination(
                route = RouteAjustes,
                label = ajustesLabel,
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_ajustes",
            ),
        )
    }

    val isOnHoy = currentDestination?.hasRoute<RouteHoy>() ?: !openCiclosInitial
    val isOnCiclos = currentDestination?.hasRoute<RouteCiclos>() ?: openCiclosInitial

    fun navigateTo(route: Any) {
        HapticEngine.click(context, hapticsEnabled, view)
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun isDestSelected(route: Any): Boolean = when (route) {
        is RouteHoy -> currentDestination?.hasRoute<RouteHoy>() == true
        is RouteCiclos -> currentDestination?.hasRoute<RouteCiclos>() == true
        is RouteProgreso -> currentDestination?.hasRoute<RouteProgreso>() == true
        is RouteAjustes -> currentDestination?.hasRoute<RouteAjustes>() == true
        else -> false
    }

    LaunchedEffect(pendingIntentAction) {
        val action = pendingIntentAction.second ?: return@LaunchedEffect
        when (action) {
            SHORTCUT_NEW_HABIT -> {
                navController.navigate(RouteHoy) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
                editingCalendar = null
                showCreateEditSheet = true
            }
            SHORTCUT_NEW_CYCLE -> {
                navController.navigate(RouteCiclos) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
                editingCycle = null
                showCreateEditCycleSheet = true
            }
            SHORTCUT_TODAY_NOTE -> {
                navController.navigate(RouteHoy) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
                openTodayNoteRequestId++
            }
            "open_ciclos" -> {
                navController.navigate(RouteCiclos) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
        onConsumeIntentAction()
    }

    CompositionLocalProvider(LocalTourRegistry provides tourRegistry) {
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (useRail) 0.dp else 84.dp),
                )
            },
            floatingActionButton = {
                if (isOnHoy && uiState.calendars.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            HapticEngine.click(context, hapticsEnabled, view)
                            editingCalendar = null
                            showCreateEditSheet = true
                        },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text("Nueva actividad", maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .padding(bottom = if (useRail) 0.dp else 84.dp)
                            .testTag("fab_new_activity"),
                    )
                } else if (isOnCiclos && uiState.cycles.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            HapticEngine.click(context, hapticsEnabled, view)
                            editingCycle = null
                            showCreateEditCycleSheet = true
                        },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text("Nuevo ciclo", maxLines = 1, softWrap = false) },
                        modifier = Modifier
                            .padding(bottom = if (useRail) 0.dp else 84.dp)
                            .testTag("fab_new_cycle"),
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(containerColor = Color.Transparent) {
                        Spacer(Modifier.weight(0.1f))
                        destinations.forEach { dest ->
                            val selected = isDestSelected(dest.route)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1, softWrap = false) },
                                modifier = Modifier
                                    .then(
                                        when (dest.testTag) {
                                            "nav_ciclos" -> Modifier.tourTarget("tour_nav_ciclos")
                                            "nav_progreso" -> Modifier.tourTarget("tour_nav_progreso")
                                            else -> Modifier
                                        },
                                    )
                                    .testTag(dest.testTag),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = if (openCiclosInitial) RouteCiclos else RouteHoy,
                        enterTransition = {
                            fadeIn(animationSpec = tween(180)) +
                                scaleIn(initialScale = 0.985f, animationSpec = tween(180))
                        },
                        exitTransition = {
                            fadeOut(animationSpec = tween(130))
                        },
                        popEnterTransition = {
                            fadeIn(animationSpec = tween(180))
                        },
                        popExitTransition = {
                            fadeOut(animationSpec = tween(130))
                        },
                        modifier = if (isExpandedLayout) {
                            Modifier.widthIn(max = 1100.dp)
                        } else {
                            Modifier.widthIn(max = 680.dp)
                        },
                    ) {
                        composable<RouteHoy> {
                            HoyScreen(
                                uiState = uiState,
                                isExpandedLayout = isExpandedLayout,
                                onViewModeChange = viewModel::setHoyViewMode,
                                onPreviousMonth = { viewModel.changeMonth(-1) },
                                onNextMonth = { viewModel.changeMonth(1) },
                                onResetToday = viewModel::resetToCurrentMonth,
                                onPreviousWeek = { viewModel.changeWeek(-1) },
                                onNextWeek = { viewModel.changeWeek(1) },
                                onResetCurrentWeek = viewModel::resetToCurrentWeek,
                                onOpenDaySheet = { day -> selectedDayForSheet = day },
                                onToggleDay = viewModel::toggleCompletion,
                                onAdjustCounter = viewModel::adjustCounter,
                                onUndoToday = { calId, day -> viewModel.undoHabitDay(calId, day) },
                                onShowFeedback = { msg ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                                    }
                                },
                                onCreateNewClick = {
                                    editingCalendar = null
                                    showCreateEditSheet = true
                                },
                                onEditCalendarClick = { cal ->
                                    editingCalendar = cal
                                    showCreateEditSheet = true
                                },
                                onArchiveCalendarClick = { cal ->
                                    viewModel.setCalendarArchived(cal, true)
                                    scope.launch {
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Actividad archivada",
                                            actionLabel = "Deshacer",
                                            duration = SnackbarDuration.Short,
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.setCalendarArchived(cal, false)
                                        }
                                    }
                                },
                                onDeleteCalendarClick = { cal ->
                                    viewModel.deleteCalendar(cal.id) {
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Actividad eliminada",
                                                actionLabel = "Deshacer",
                                                duration = SnackbarDuration.Short,
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.undoDeleteCalendar()
                                            }
                                        }
                                    }
                                },
                                onEnterDemoMode = viewModel::enterDemoMode,
                                onExitDemoMode = viewModel::exitDemoMode,
                                onSaveDailyNote = viewModel::saveDailyNote,
                                onMoveCalendarUp = { id -> viewModel.moveCalendar(id, -1) },
                                onMoveCalendarDown = { id -> viewModel.moveCalendar(id, +1) },
                                openTodayNoteRequestId = openTodayNoteRequestId,
                                onOpenArchivedClick = { showArchivedDialog = true },
                                onTestDemoNotification = triggerDemoNotification,
                            )
                        }
                        composable<RouteCiclos> {
                            CiclosScreen(
                                uiState = uiState,
                                isExpandedLayout = isExpandedLayout,
                                onCompleteCycleToday = { cycleId ->
                                    viewModel.completeCycleToday(cycleId) {
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Ciclo reiniciado",
                                                actionLabel = "Deshacer",
                                                duration = SnackbarDuration.Short,
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.undoLastCycleCompletion()
                                            }
                                        }
                                    }
                                },
                                onUndoCycleCompletion = viewModel::undoCycleCompletion,
                                onCreateCycleClick = {
                                    editingCycle = null
                                    showCreateEditCycleSheet = true
                                },
                                onEditCycleClick = { cycle ->
                                    editingCycle = cycle
                                    showCreateEditCycleSheet = true
                                },
                                onArchiveCycleClick = { cycle ->
                                    viewModel.setCycleArchived(cycle, true)
                                    scope.launch {
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Ciclo archivado",
                                            actionLabel = "Deshacer",
                                            duration = SnackbarDuration.Short,
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.setCycleArchived(cycle, false)
                                        }
                                    }
                                },
                                onDeleteCycleClick = { cycle ->
                                    viewModel.deleteCycle(cycle.id) {
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Ciclo eliminado",
                                                actionLabel = "Deshacer",
                                                duration = SnackbarDuration.Short,
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.undoDeleteCycle()
                                            }
                                        }
                                    }
                                },
                                onDismissHint = { viewModel.setHasSeenCiclosHint(true) },
                                onEnterDemoMode = viewModel::enterDemoMode,
                                onExitDemoMode = viewModel::exitDemoMode,
                                onMoveCycleUp = { id -> viewModel.moveCycle(id, -1) },
                                onMoveCycleDown = { id -> viewModel.moveCycle(id, +1) },
                                onOpenArchivedClick = { showArchivedDialog = true },
                                onTestDemoNotification = triggerDemoNotification,
                            )
                        }
                        composable<RouteProgreso> {
                            ProgressScreen(
                                uiState = uiState,
                                isExpandedLayout = isExpandedLayout,
                                onSelectFilterCalendar = viewModel::setFilterCalendar,
                                onSelectRange = viewModel::setProgressRange,
                                onSelectProgressYear = viewModel::selectProgressYear,
                                onStepProgressYear = viewModel::stepProgressYear,
                                onSetHeatmapVisibleWeeks = viewModel::setHeatmapVisibleWeeks,
                                onOpenDaySheet = { day -> selectedDayForSheet = day },
                                onDismissHint = { viewModel.setHasSeenProgresoHint(true) },
                                onExitDemoMode = viewModel::exitDemoMode,
                                onTestDemoNotification = triggerDemoNotification,
                            )
                        }
                        composable<RouteAjustes> {
                            SettingsScreen(
                                uiState = uiState,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetColorStyle = viewModel::setColorStyle,
                                onSetCustomAccentIndex = viewModel::setCustomAccentIndex,
                                onSetPureBlack = viewModel::setPureBlack,
                                onSetPureWhiteGlass = viewModel::setPureWhiteGlass,
                                onSetOutlinesEnabled = viewModel::setOutlinesEnabled,
                                onSetBlurEnabled = viewModel::setBlurEnabled,
                                onSetBackgroundPattern = viewModel::setBackgroundPattern,
                                onSetPatternIntensity = viewModel::setPatternIntensity,
                                onSetShowGreeting = viewModel::setShowGreeting,
                                onSetHapticsEnabled = viewModel::setHapticsEnabled,
                                onSetWeeklySummaryEnabled = viewModel::setWeeklySummaryEnabled,
                                onSetWeekStartDay = viewModel::setWeekStartDay,
                                onSetUiScale = viewModel::setUiScale,
                                onSetCardSkin = viewModel::setCardSkin,
                                onSetSurfaceOpacity = viewModel::setSurfaceOpacity,
                                onSetAppLauncherIcon = { icon ->
                                    viewModel.setAppLauncherIcon(icon)
                                    LauncherIconManager.applyIcon(context = context, selected = icon)
                                },
                                onSetAppLanguage = viewModel::setAppLanguage,
                                onSetWidgetBgOpacity = viewModel::setWidgetBgOpacity,
                                onSetWidgetShowOutlines = viewModel::setWidgetShowOutlines,
                                onSetWidgetAccentOverride = viewModel::setWidgetAccentOverride,
                                onStartGuidedTour = {
                                    tourStepIndex = 0
                                    showGuidedTour = true
                                    navController.navigate(RouteHoy) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onToggleWidgetVisibility = viewModel::toggleWidgetVisibility,
                                onRestoreArchivedCalendar = { cal ->
                                    viewModel.setCalendarArchived(cal, false)
                                },
                                onDeleteArchivedCalendar = { cal ->
                                    viewModel.deleteCalendar(cal.id)
                                },
                                onRestoreArchivedCycle = { cycle ->
                                    viewModel.setCycleArchived(cycle, false)
                                },
                                onDeleteArchivedCycle = { cycle ->
                                    viewModel.deleteCycle(cycle.id)
                                },
                                onShowOnboarding = onReplayOnboarding,
                                onEnterDemoMode = viewModel::enterDemoMode,
                                onExitDemoMode = viewModel::exitDemoMode,
                                onExportBackupJson = viewModel::exportBackupJson,
                                onImportBackupJson = viewModel::importBackupJson,
                                onClearAllData = viewModel::clearAllData,
                                onShowMessage = { msg ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                                    }
                                },
                                onTestDemoNotification = triggerDemoNotification,
                            )
                        }
                    }
                }
            }
        }

        // Soft vertical gradient scrim behind floating pill nav so scrolling content never clashes
        if (!useRail) {
            val fadeBg = MaterialTheme.colorScheme.background
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(118.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                fadeBg.copy(alpha = 0.86f),
                                fadeBg,
                            ),
                        ),
                    )
                    .testTag("bottom_nav_gradient_scrim"),
            )

            FloatingPillBottomNav(
                destinations = destinations,
                isSelected = { isDestSelected(it) },
                onSelect = { navigateTo(it) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        if (showGuidedTour) {
            InteractiveTourOverlay(
                currentStepIndex = tourStepIndex,
                registry = tourRegistry,
                onNext = {
                    if (tourStepIndex < defaultGuidedTourSteps.lastIndex) {
                        tourStepIndex++
                    } else {
                        showGuidedTour = false
                        viewModel.setHasSeenGuidedTour(true)
                    }
                },
                onSkip = {
                    showGuidedTour = false
                    viewModel.setHasSeenGuidedTour(true)
                },
            )
        }
    }
    }

    if (showCreateEditSheet) {
        CreateEditActivitySheet(
            editingCalendar = editingCalendar,
            onDismiss = { showCreateEditSheet = false },
            onSave = { name, subtitle, iconKey, emoji, colorIndex, weeklyGoalDays, habitMode, dailyGoalCount, showInWidget ->
                val target = editingCalendar
                if (target == null) {
                    viewModel.createCalendar(
                        name = name,
                        subtitle = subtitle,
                        iconKey = iconKey,
                        emoji = emoji,
                        colorIndex = colorIndex,
                        weeklyGoalDays = weeklyGoalDays,
                        habitMode = habitMode,
                        dailyGoalCount = dailyGoalCount,
                        showInWidget = showInWidget,
                    )
                } else {
                    viewModel.updateCalendar(
                        target.copy(
                            name = name,
                            subtitle = subtitle,
                            iconKey = iconKey,
                            emoji = emoji,
                            colorIndex = colorIndex,
                            weeklyGoalDays = weeklyGoalDays,
                            habitMode = habitMode.name,
                            dailyGoalCount = dailyGoalCount,
                            showInWidget = showInWidget,
                        ),
                    )
                }
                showCreateEditSheet = false
            },
            onDelete = editingCalendar?.let { target ->
                { id ->
                    showCreateEditSheet = false
                    viewModel.deleteCalendar(id) {
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Actividad eliminada",
                                actionLabel = "Deshacer",
                                duration = SnackbarDuration.Short,
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.undoDeleteCalendar()
                            }
                        }
                    }
                }
            },
        )
    }

    selectedDayForSheet?.let { day ->
        if (uiState.calendars.isNotEmpty()) {
            val startsOnSunday = uiState.appearance.weekStartDay == WeekStartDay.SUNDAY
            val weekStart = DateHelper.startOfWeekEpochDay(day, startsOnSunday)
            val weeklyMetList = uiState.weeklyGoalsMetByWeekStart[weekStart].orEmpty()
            DayQuickToggleSheet(
                epochDay = day,
                calendars = uiState.calendars,
                weeklyMetInWeek = weeklyMetList,
                initialNote = uiState.dailyNotes[day].orEmpty(),
                onToggleDay = viewModel::toggleCompletion,
                onAdjustCounter = viewModel::adjustCounter,
                onSaveNote = viewModel::saveDailyNote,
                onDismiss = { selectedDayForSheet = null },
            )
        }
    }

    if (showCreateEditCycleSheet) {
        CreateEditCycleSheet(
            editingCycle = editingCycle,
            onDismiss = { showCreateEditCycleSheet = false },
            onSave = { name, subtitle, iconKey, emoji, colorIndex, intervalDays, reminderEnabled, reminderHour, reminderMinute, scheduleType, daysBefore, weekdaysMask, reminderMessage, snoozeMinutes ->
                val target = editingCycle
                if (target == null) {
                    viewModel.createCycle(
                        name = name,
                        subtitle = subtitle,
                        iconKey = iconKey,
                        emoji = emoji,
                        colorIndex = colorIndex,
                        intervalDays = intervalDays,
                        reminderEnabled = reminderEnabled,
                        reminderHour = reminderHour,
                        reminderMinute = reminderMinute,
                        reminderScheduleType = scheduleType,
                        reminderDaysBefore = daysBefore,
                        reminderWeekdaysMask = weekdaysMask,
                        reminderMessage = reminderMessage,
                        snoozeMinutes = snoozeMinutes,
                    )
                } else {
                    viewModel.updateCycle(
                        target.copy(
                            name = name,
                            subtitle = subtitle,
                            iconKey = iconKey,
                            emoji = emoji,
                            colorIndex = colorIndex,
                            intervalDays = intervalDays,
                            reminderEnabled = reminderEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                            reminderScheduleType = scheduleType.name,
                            reminderDaysBefore = daysBefore,
                            reminderWeekdaysMask = weekdaysMask,
                            reminderMessage = reminderMessage,
                            snoozeMinutes = snoozeMinutes,
                        ),
                    )
                }
                showCreateEditCycleSheet = false
            },
            onDelete = editingCycle?.let { target ->
                { id ->
                    showCreateEditCycleSheet = false
                    viewModel.deleteCycle(id) {
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Ciclo eliminado",
                                actionLabel = "Deshacer",
                                duration = SnackbarDuration.Short,
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.undoDeleteCycle()
                            }
                        }
                    }
                }
            },
        )
    }

    if (showArchivedDialog) {
        ArchivedItemsDialog(
            archivedCalendars = uiState.archivedCalendars,
            archivedCycles = uiState.archivedCycles,
            onRestoreCalendar = { cal -> viewModel.setCalendarArchived(cal, false) },
            onDeleteCalendar = { cal -> viewModel.deleteCalendar(cal.id) },
            onRestoreCycle = { cycle -> viewModel.setCycleArchived(cycle, false) },
            onDeleteCycle = { cycle -> viewModel.deleteCycle(cycle.id) },
            onDismiss = { showArchivedDialog = false },
        )
    }
}

@Composable
private fun FloatingPillBottomNav(
    destinations: List<TopLevelDestination>,
    isSelected: (Any) -> Boolean,
    onSelect: (Any) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val containerColor = style.floatingBarContainerColor()
    val borderStroke = style.cardBorder() ?: if (style.effectiveBlurEnabled) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    } else {
        null
    }
    val elevation = if (style.pureBlack || style.surfaceOpacity < 0.96f) 0.dp else 6.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = containerColor,
            contentColor = style.cardContentColor(containerColor),
            border = borderStroke,
            tonalElevation = elevation,
            shadowElevation = if (elevation > 0.dp) 8.dp else 0.dp,
            modifier = Modifier.widthIn(max = 520.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEach { dest ->
                    val selected = isSelected(dest.route)
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                        label = "nav_pill_bg",
                    )
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.1f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "nav_icon_scale",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .clickable { onSelect(dest.route) }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .then(
                                when (dest.testTag) {
                                    "nav_ciclos" -> Modifier.tourTarget("tour_nav_ciclos")
                                    "nav_progreso" -> Modifier.tourTarget("tour_nav_progreso")
                                    else -> Modifier
                                },
                            )
                            .testTag(dest.testTag),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = contentColor,
                                modifier = Modifier.size(21.dp).scale(iconScale),
                            )
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
