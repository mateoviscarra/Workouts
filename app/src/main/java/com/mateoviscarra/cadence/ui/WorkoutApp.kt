package com.mateoviscarra.cadence.ui

import android.content.Context
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mateoviscarra.cadence.calendar.CalendarManager
import com.mateoviscarra.cadence.data.persist.WorkoutStateStore
import com.mateoviscarra.cadence.network.AiAnalysisCoordinator
import com.mateoviscarra.cadence.ui.theme.ThemePreferenceStore
import com.mateoviscarra.cadence.viewmodel.WorkoutPlanViewModel

private const val ROUTE_WORKOUTS = "workouts"
private const val ROUTE_EXERCISES = "exercises"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_NUTRITION = "nutrition"
private const val ROUTE_ROUTINE_EDITOR = "routine_editor"
private const val ROUTE_DETAIL = "workout_detail"
private const val ROUTE_EDIT = "workout_edit"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_CALENDAR_SETTINGS = "calendar_settings"
private const val ROUTE_CUSTOM = "custom_workout"

private const val NAV_PREFS_NAME = "nav_state_prefs"
private const val KEY_LAST_ROUTE = "last_route"
private const val KEY_LAST_ROUTE_TS = "last_route_ts"
private const val NAV_RESTORE_WINDOW_MS = 4L * 60L * 60L * 1000L

fun workoutDetailRoute(index: Int) = "$ROUTE_DETAIL/$index"

fun routineEditorRoute(dayIndex: Int = -1) = "$ROUTE_ROUTINE_EDITOR/$dayIndex"

private fun workoutEditRoute(dayIndex: Int, slotIndex: Int, pageIndex: Int) =
    "$ROUTE_EDIT/$dayIndex/$slotIndex/$pageIndex"

@Composable
fun WorkoutApp(
    viewModel: WorkoutPlanViewModel = viewModel(),
    themeStore: ThemePreferenceStore? = null
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val actualThemeStore = themeStore ?: remember { ThemePreferenceStore(context.applicationContext) }
    val store = remember { WorkoutStateStore(context.applicationContext) }
    val calendarManager = remember { CalendarManager(context.applicationContext) }
    
    val plan by viewModel.plan.collectAsStateWithLifecycle()
    val legacyPlan by viewModel.legacyPlan.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevelRoute = currentRoute in listOf(ROUTE_WORKOUTS, ROUTE_NUTRITION)

    val navPrefs = remember {
        context.applicationContext.getSharedPreferences(NAV_PREFS_NAME, Context.MODE_PRIVATE)
    }
    var didAttemptRestore by rememberSaveable { mutableStateOf(false) }
    val openNutritionEvent by AiAnalysisCoordinator.openNutritionEvent.collectAsStateWithLifecycle()

    LaunchedEffect(openNutritionEvent) {
        if (openNutritionEvent > 0L) {
            AiAnalysisCoordinator.consumeOpenNutritionEvent()
            navController.navigate(ROUTE_NUTRITION) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // Restore active workout/nutrition screen if Android killed the process while backgrounded
    LaunchedEffect(Unit) {
        if (!didAttemptRestore) {
            didAttemptRestore = true
            val current = navController.currentBackStackEntry?.destination?.route
            if (current == ROUTE_WORKOUTS) {
                val savedRoute = navPrefs.getString(KEY_LAST_ROUTE, null)
                val savedTs = navPrefs.getLong(KEY_LAST_ROUTE_TS, 0L)
                val isFresh = savedTs > 0L && (System.currentTimeMillis() - savedTs) <= NAV_RESTORE_WINDOW_MS
                if (!savedRoute.isNullOrBlank() && savedRoute != ROUTE_WORKOUTS && isFresh) {
                    val isValidDetail = if (savedRoute.startsWith("$ROUTE_DETAIL/")) {
                        val idx = savedRoute.removePrefix("$ROUTE_DETAIL/").toIntOrNull()
                        idx != null && idx in legacyPlan.schedule.indices
                    } else {
                        savedRoute in listOf(ROUTE_CUSTOM, ROUTE_NUTRITION)
                    }
                    if (isValidDetail) {
                        if (savedRoute == ROUTE_NUTRITION) {
                            navController.navigate(ROUTE_NUTRITION) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        } else {
                            navController.navigate(savedRoute) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }
        }
    }

    // Persist current concrete route whenever navigation settles
    LaunchedEffect(navBackStackEntry) {
        val entry = navBackStackEntry ?: return@LaunchedEffect
        val route = entry.destination.route ?: return@LaunchedEffect
        val concreteRoute = when {
            route == ROUTE_WORKOUTS -> ROUTE_WORKOUTS
            route == "$ROUTE_DETAIL/{index}" -> {
                val idx = entry.arguments?.getInt("index")
                if (idx != null) workoutDetailRoute(idx) else null
            }
            route == ROUTE_CUSTOM -> ROUTE_CUSTOM
            route == ROUTE_NUTRITION -> ROUTE_NUTRITION
            else -> null
        }
        if (concreteRoute == ROUTE_WORKOUTS) {
            navPrefs.edit().remove(KEY_LAST_ROUTE).remove(KEY_LAST_ROUTE_TS).apply()
        } else if (concreteRoute != null) {
            navPrefs.edit()
                .putString(KEY_LAST_ROUTE, concreteRoute)
                .putLong(KEY_LAST_ROUTE_TS, System.currentTimeMillis())
                .apply()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isTopLevelRoute) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.FitnessCenter, contentDescription = "Workouts") },
                        label = { Text("Workouts") },
                        selected = currentRoute == ROUTE_WORKOUTS,
                        onClick = {
                            if (currentRoute != ROUTE_WORKOUTS) {
                                navController.navigate(ROUTE_WORKOUTS) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = false
                                }
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Restaurant, contentDescription = "Nutrition") },
                        label = { Text("Nutrition") },
                        selected = currentRoute == ROUTE_NUTRITION,
                        onClick = {
                            if (currentRoute != ROUTE_NUTRITION) {
                                navController.navigate(ROUTE_NUTRITION) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_WORKOUTS,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ROUTE_WORKOUTS) {
                WorkoutsScreen(
                    workoutDays = legacyPlan.schedule,
                    categories = plan.categories,
                    onDaySelected = { index ->
                        navController.navigate(workoutDetailRoute(index))
                    },
                    onSettingsClick = {
                        navController.navigate(ROUTE_SETTINGS)
                    },
                    onCustomClick = {
                        navController.navigate(ROUTE_CUSTOM)
                    },
                    onEditRoutineClick = { index ->
                        navController.navigate(routineEditorRoute(index))
                    },
                    onNewRoutineClick = {
                        navController.navigate(routineEditorRoute(-1))
                    },
                    onMoveDay = { fromIndex, toIndex ->
                        viewModel.moveDay(fromIndex, toIndex)
                    },
                    onAddExercise = { categoryId, exercise ->
                        viewModel.addExerciseToCategory(categoryId, exercise)
                    },
                    onEditExercise = { categoryId, exercise ->
                        viewModel.editExerciseInCategory(categoryId, exercise)
                    },
                    onDeleteExercise = { categoryId, exerciseId ->
                        viewModel.deleteExerciseFromCategory(categoryId, exerciseId)
                    },
                    onAddCategory = { name ->
                        viewModel.addCategory(name)
                    },
                    onDeleteCategory = { categoryId ->
                        viewModel.deleteCategory(categoryId)
                    }
                )
            }
            composable(ROUTE_EXERCISES) {
                ExerciseLibraryScreen(
                    categories = plan.categories,
                    onAddExercise = { categoryId, exercise ->
                        viewModel.addExerciseToCategory(categoryId, exercise)
                    },
                    onEditExercise = { categoryId, exercise ->
                        viewModel.editExerciseInCategory(categoryId, exercise)
                    },
                    onDeleteExercise = { categoryId, exerciseId ->
                        viewModel.deleteExerciseFromCategory(categoryId, exerciseId)
                    },
                    onAddCategory = { name ->
                        viewModel.addCategory(name)
                    },
                    onDeleteCategory = { categoryId ->
                        viewModel.deleteCategory(categoryId)
                    }
                )
            }
            composable(ROUTE_HISTORY) {
                HistoryScreen(
                    onBack = null
                )
            }
            composable(ROUTE_NUTRITION) {
                NutritionScreen(
                    onNavigateToSettings = {
                        navController.navigate(ROUTE_SETTINGS)
                    }
                )
            }
            composable(
                route = "$ROUTE_ROUTINE_EDITOR/{dayIndex}",
                arguments = listOf(
                    navArgument("dayIndex") { type = NavType.IntType }
                )
            ) { entry ->
                val dayIndex = entry.arguments?.getInt("dayIndex") ?: -1
                val initialDay = if (dayIndex in plan.days.indices) plan.days[dayIndex] else null
                val allExercises = remember(plan.categories) { plan.allExercises() }

                RoutineEditorScreen(
                    initialDay = initialDay,
                    categories = plan.categories,
                    allExercises = allExercises,
                    onBack = { navController.popBackStack() },
                    onSave = { savedDay ->
                        if (dayIndex in plan.days.indices) {
                            val originalDay = plan.days[dayIndex]
                            viewModel.updateDay(originalDay.day, savedDay)
                        } else {
                            viewModel.addDay(savedDay)
                        }
                        navController.popBackStack()
                    },
                    onDelete = if (dayIndex in plan.days.indices) {
                        {
                            val originalDay = plan.days[dayIndex]
                            viewModel.deleteDay(originalDay.day)
                            navController.popBackStack()
                        }
                    } else null,
                    onAddExerciseToCatalog = { categoryId, exercise ->
                        viewModel.addExerciseToCategory(categoryId, exercise)
                    }
                )
            }
            composable(
                route = "$ROUTE_DETAIL/{index}",
                arguments = listOf(
                    navArgument("index") { type = NavType.IntType }
                )
            ) { entry ->
                val index = entry.arguments?.getInt("index") ?: return@composable
                val day = legacyPlan.schedule.getOrNull(index) ?: return@composable
                WorkoutDetailScreen(
                    workoutPlan = legacyPlan,
                    dayKey = day.day,
                    workoutDay = day,
                    onBack = { navController.popBackStack() },
                    onEditVariation = { slotIndex, pageIndex ->
                        navController.navigate(workoutEditRoute(index, slotIndex, pageIndex))
                    },
                    onEditRoutine = {
                        navController.navigate(routineEditorRoute(index))
                    },
                    calendarManager = calendarManager,
                    planViewModel = viewModel
                )
            }
            composable(
                route = "$ROUTE_EDIT/{dayIndex}/{slotIndex}/{pageIndex}",
                arguments = listOf(
                    navArgument("dayIndex") { type = NavType.IntType },
                    navArgument("slotIndex") { type = NavType.IntType },
                    navArgument("pageIndex") { type = NavType.IntType }
                )
            ) { entry ->
                val dayIndex = entry.arguments?.getInt("dayIndex") ?: return@composable
                val slotIndex = entry.arguments?.getInt("slotIndex") ?: return@composable
                val pageIndex = entry.arguments?.getInt("pageIndex") ?: return@composable
                
                val day = legacyPlan.schedule.getOrNull(dayIndex) ?: return@composable
                EditVariationScreen(
                    workoutPlan = legacyPlan,
                    dayKey = day.day,
                    workoutDay = day,
                    slotIndex = slotIndex,
                    pageIndex = pageIndex,
                    store = store,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(ROUTE_SETTINGS) {
                SettingsScreen(
                    workoutPlan = legacyPlan,
                    calendarManager = calendarManager,
                    themeStore = actualThemeStore,
                    onBack = { navController.popBackStack() },
                    onCalendarSettingsClick = {
                        navController.navigate(ROUTE_CALENDAR_SETTINGS)
                    },
                    onDataRestored = {
                        viewModel.reloadPlan()
                    }
                )
            }
            composable(ROUTE_CALENDAR_SETTINGS) {
                com.mateoviscarra.cadence.calendar.CalendarSettingsScreen(
                    onBack = { navController.popBackStack() },
                    calendarManager = calendarManager
                )
            }
            composable(ROUTE_CUSTOM) {
                CustomWorkoutScreen(
                    calendarManager = calendarManager,
                    categories = plan.categories,
                    store = store,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
