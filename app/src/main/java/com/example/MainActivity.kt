package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.repository.HabitCalendarRepository
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.components.CreateEditActivitySheet
import com.example.ui.components.DayQuickToggleSheet
import com.example.ui.screens.CalendarsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.OneAtATimeTheme
import com.example.util.DateHelper
import com.example.widget.OneAtATimeWidget
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object RouteCalendars

@Serializable
data object RouteProgress

@Serializable
data object RouteSettings

private data class TopLevelDestination(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContext = applicationContext
        val database = AppDatabase.getInstance(appContext)
        val repository = HabitCalendarRepository(
            habitDao = database.habitDao(),
            onDataChangedForWidget = {
                runCatching { OneAtATimeWidget().updateAll(appContext) }
            },
        )
        val themePrefs = ThemePreferencesRepository(appContext)

        setContent {
            val widthSizeClass = calculateWindowSizeClass(this).widthSizeClass
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(repository, themePrefs),
            )
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

            val isDark = when (uiState.appearance.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            OneAtATimeTheme(
                darkTheme = isDark,
                dynamicColor = uiState.appearance.useDynamicColor,
            ) {
                OneAtATimeApp(
                    uiState = uiState,
                    isDarkTheme = isDark,
                    widthSizeClass = widthSizeClass,
                    viewModel = mainViewModel,
                )
            }
        }
    }
}

@Composable
private fun OneAtATimeApp(
    uiState: MainUiState,
    isDarkTheme: Boolean,
    widthSizeClass: WindowWidthSizeClass,
    viewModel: MainViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showCreateEditSheet by remember { mutableStateOf(false) }
    var editingCalendar by remember { mutableStateOf<ActivityCalendarEntity?>(null) }
    var selectedDayForSheet by remember { mutableStateOf<Long?>(null) }

    val useRail = widthSizeClass != WindowWidthSizeClass.Compact
    val isExpandedLayout = widthSizeClass == WindowWidthSizeClass.Expanded

    val destinations = remember {
        listOf(
            TopLevelDestination(
                route = RouteCalendars,
                labelRes = R.string.nav_calendars,
                selectedIcon = Icons.Rounded.CalendarMonth,
                unselectedIcon = Icons.Outlined.CalendarMonth,
                testTag = "nav_calendars",
            ),
            TopLevelDestination(
                route = RouteProgress,
                labelRes = R.string.nav_progress,
                selectedIcon = Icons.Rounded.BarChart,
                unselectedIcon = Icons.Outlined.BarChart,
                testTag = "nav_progress",
            ),
            TopLevelDestination(
                route = RouteSettings,
                labelRes = R.string.nav_settings,
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_settings",
            ),
        )
    }

    val isOnCalendars = currentDestination?.hasRoute<RouteCalendars>() ?: true

    fun navigateTo(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (isOnCalendars && uiState.calendars.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingCalendar = null
                        showCreateEditSheet = true
                    },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.new_activity)) },
                    modifier = Modifier.testTag("fab_new_activity"),
                )
            }
        },
        bottomBar = {
            if (!useRail) {
                NavigationBar {
                    destinations.forEach { dest ->
                        val selected = when (dest.route) {
                            is RouteCalendars -> currentDestination?.hasRoute<RouteCalendars>() == true
                            is RouteProgress -> currentDestination?.hasRoute<RouteProgress>() == true
                            is RouteSettings -> currentDestination?.hasRoute<RouteSettings>() == true
                            else -> false
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTo(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes),
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            modifier = Modifier.testTag(dest.testTag),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (useRail) {
                NavigationRail {
                    Spacer(Modifier.weight(0.1f))
                    destinations.forEach { dest ->
                        val selected = when (dest.route) {
                            is RouteCalendars -> currentDestination?.hasRoute<RouteCalendars>() == true
                            is RouteProgress -> currentDestination?.hasRoute<RouteProgress>() == true
                            is RouteSettings -> currentDestination?.hasRoute<RouteSettings>() == true
                            else -> false
                        }
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTo(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes),
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            modifier = Modifier.testTag(dest.testTag),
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
                    startDestination = RouteCalendars,
                    modifier = if (isExpandedLayout) {
                        Modifier.widthIn(max = 1100.dp)
                    } else {
                        Modifier.widthIn(max = 680.dp)
                    },
                ) {
                    composable<RouteCalendars> {
                        CalendarsScreen(
                            uiState = uiState,
                            isDarkTheme = isDarkTheme,
                            isExpandedLayout = isExpandedLayout,
                            onViewModeChange = viewModel::setViewMode,
                            onPreviousMonth = { viewModel.changeMonth(-1) },
                            onNextMonth = { viewModel.changeMonth(1) },
                            onResetToday = viewModel::resetToCurrentMonth,
                            onOpenDaySheet = { day -> selectedDayForSheet = day },
                            onToggleDay = viewModel::toggleCompletion,
                            onCreateNewClick = {
                                editingCalendar = null
                                showCreateEditSheet = true
                            },
                            onEditCalendarClick = { cal ->
                                editingCalendar = cal
                                showCreateEditSheet = true
                            },
                            onLoadDemoData = viewModel::seedSampleData,
                        )
                    }
                    composable<RouteProgress> {
                        ProgressScreen(
                            uiState = uiState,
                            isDarkTheme = isDarkTheme,
                            isExpandedLayout = isExpandedLayout,
                            onSelectFilterCalendar = viewModel::setFilterCalendar,
                            onSelectRange = viewModel::setProgressRange,
                            onOpenDaySheet = { day -> selectedDayForSheet = day },
                        )
                    }
                    composable<RouteSettings> {
                        SettingsScreen(
                            uiState = uiState,
                            isDarkTheme = isDarkTheme,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetDynamicColor = viewModel::setDynamicColor,
                            onToggleWidgetVisibility = viewModel::toggleWidgetVisibility,
                            onSeedSampleData = viewModel::seedSampleData,
                            onClearAllData = viewModel::clearAllData,
                        )
                    }
                }
            }
        }
    }

    if (showCreateEditSheet) {
        CreateEditActivitySheet(
            editingCalendar = editingCalendar,
            isDarkTheme = isDarkTheme,
            onDismiss = { showCreateEditSheet = false },
            onSave = { name, iconKey, colorIndex, weeklyGoalDays, showInWidget ->
                val target = editingCalendar
                if (target == null) {
                    viewModel.createCalendar(name, iconKey, colorIndex, weeklyGoalDays, showInWidget)
                } else {
                    viewModel.updateCalendar(
                        target.copy(
                            name = name,
                            iconKey = iconKey,
                            colorIndex = colorIndex,
                            weeklyGoalDays = weeklyGoalDays,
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
                                message = context.getString(R.string.activity_deleted),
                                actionLabel = context.getString(R.string.undo),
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
            val weekStart = DateHelper.startOfWeekEpochDay(day)
            val weeklyMetList = uiState.weeklyGoalsMetByWeekStart[weekStart].orEmpty()
            DayQuickToggleSheet(
                epochDay = day,
                calendars = uiState.calendars,
                weeklyMetInWeek = weeklyMetList,
                isDarkTheme = isDarkTheme,
                onToggleDay = viewModel::toggleCompletion,
                onDismiss = { selectedDayForSheet = null },
            )
        }
    }
}
