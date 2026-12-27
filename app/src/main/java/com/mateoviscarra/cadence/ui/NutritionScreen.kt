package com.mateoviscarra.cadence.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mateoviscarra.cadence.data.DayContextNote
import com.mateoviscarra.cadence.data.DayContextNoteRepository
import com.mateoviscarra.cadence.data.DayNutritionTotals
import com.mateoviscarra.cadence.data.EntrySource
import com.mateoviscarra.cadence.data.FoodLogEntry
import com.mateoviscarra.cadence.data.HandScaleReference
import com.mateoviscarra.cadence.data.MealIngredient
import com.mateoviscarra.cadence.data.MealSlot
import com.mateoviscarra.cadence.data.NutritionGoals
import com.mateoviscarra.cadence.data.PillLogEntry
import com.mateoviscarra.cadence.data.SavedMeal
import com.mateoviscarra.cadence.data.SupplementPill
import com.mateoviscarra.cadence.data.UserProfile
import com.mateoviscarra.cadence.data.WeightLogEntry
import com.mateoviscarra.cadence.data.persist.WeightUnit
import com.mateoviscarra.cadence.network.FoodScanResult
import com.mateoviscarra.cadence.network.GeminiVisionClient
import com.mateoviscarra.cadence.ui.theme.MonoNumberBoldStyle
import com.mateoviscarra.cadence.ui.theme.MonoNumberStyle
import com.mateoviscarra.cadence.ui.theme.cadenceColors
import com.mateoviscarra.cadence.viewmodel.NutritionViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.Normalizer
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun NutritionScreen(
    viewModel: NutritionViewModel = viewModel(),
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val visionClient = remember { GeminiVisionClient(context.applicationContext) }
    val dayContextRepo = remember { DayContextNoteRepository(context.applicationContext) }
    val dayContextNotes by dayContextRepo.notes.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val selectedDateIso by viewModel.selectedDate.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val dayTotals by viewModel.currentDayTotals.collectAsStateWithLifecycle()
    val dayLogs by viewModel.currentDayLogs.collectAsStateWithLifecycle()
    val allFoodLogs by viewModel.allFoodLogs.collectAsStateWithLifecycle()
    val savedMeals by viewModel.savedMeals.collectAsStateWithLifecycle()
    val allWeightLogs by viewModel.allWeightLogs.collectAsStateWithLifecycle()
    val supplements by viewModel.supplements.collectAsStateWithLifecycle()
    val dayPillLogs by viewModel.currentDayPillLogs.collectAsStateWithLifecycle()
    val allPillLogs by viewModel.allPillLogs.collectAsStateWithLifecycle()
    val currentDayWeight by viewModel.currentDayWeight.collectAsStateWithLifecycle()
    val latestWeight by viewModel.latestWeight.collectAsStateWithLifecycle()
    val sevenDayAverageWeight by viewModel.sevenDayAverageWeight.collectAsStateWithLifecycle()
    val weeklyWeightDelta by viewModel.weeklyWeightDelta.collectAsStateWithLifecycle()
    val apiKey by viewModel.geminiApiKey.collectAsStateWithLifecycle()
    val aiPrompt by viewModel.aiPrompt.collectAsStateWithLifecycle()
    val handScaleRef by viewModel.handScaleRef.collectAsStateWithLifecycle()

    // Dialog & Sheet States
    var showQuickAddDialog by remember { mutableStateOf(false) }
    var showPastFoodSearch by remember { mutableStateOf(false) }
    var showCoachSheet by remember { mutableStateOf(false) }
    var showContextNoteDialog by remember { mutableStateOf(false) }
    var contextNoteToEdit by remember { mutableStateOf<DayContextNote?>(null) }
    var missingServicePrompt by remember { mutableStateOf<String?>(null) }
    var entryToEdit by remember { mutableStateOf<FoodLogEntry?>(null) }
    var entryToDuplicate by remember { mutableStateOf<FoodLogEntry?>(null) }
    var initialSlotForAdd by remember { mutableStateOf(MealSlot.LUNCH) }

    var showStapleEditorDialog by remember { mutableStateOf(false) }
    var stapleToEdit by remember { mutableStateOf<SavedMeal?>(null) }
    var stapleToDelete by remember { mutableStateOf<SavedMeal?>(null) }

    var showPillEditorDialog by remember { mutableStateOf(false) }
    var pillToEdit by remember { mutableStateOf<SupplementPill?>(null) }
    var pillToDelete by remember { mutableStateOf<SupplementPill?>(null) }
    var staplesSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Staple Meals, 1 = Pills & Supplements

    var showWeightDialog by remember { mutableStateOf(false) }
    var weightLogToEdit by remember { mutableStateOf<WeightLogEntry?>(null) }
    var weightLogToDelete by remember { mutableStateOf<WeightLogEntry?>(null) }

    val aiScanState by viewModel.aiScanState.collectAsStateWithLifecycle()
    val menuCoachState by viewModel.menuCoachState.collectAsStateWithLifecycle()

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onScanCameraResult(success)
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        viewModel.onScanGalleryResult(uris)
    }

    val menuCameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onMenuCameraResult(success)
    }

    val menuGalleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        viewModel.onMenuGalleryResult(uris)
    }

    fun startCameraCapture() {
        val cacheDir = File(context.cacheDir, "camera").apply { mkdirs() }
        val tempFile = File(cacheDir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
        viewModel.setScanCameraTempUri(uri)
        cameraLauncher.launch(uri)
    }

    fun startMenuCameraCapture() {
        val cacheDir = File(context.cacheDir, "camera_menu").apply { mkdirs() }
        val tempFile = File(cacheDir, "menu_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
        viewModel.setMenuCameraTempUri(uri)
        menuCameraLauncher.launch(uri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nutrition",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showCoachSheet = true }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Ask Gemini Coach")
                    }
                    IconButton(onClick = { showPastFoodSearch = true }) {
                        Icon(Icons.Default.Search, contentDescription = "Search Past Foods")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Three Pillars of Nutrition: Daily Log | Staples & Pills | Weight & Trends
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    text = {
                        Text(
                            text = "Daily Log",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    text = {
                        Text(
                            text = "Staples & Pills",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    text = {
                        Text(
                            text = "Weight & Trends",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                )
            }

            when (selectedTab) {
                0 -> {
                    // TAB 0: DAILY LOG
                    val bgStatus = when {
                        aiScanState.isAnalyzing && aiScanState.backgroundMode ->
                            aiScanState.statusText.ifBlank { "Analyzing meal in background..." }
                        menuCoachState.isAnalyzing && menuCoachState.backgroundMode ->
                            menuCoachState.statusText.ifBlank { "Consulting Menu Coach in background..." }
                        else -> null
                    }
                    DailyLogView(
                        selectedDateIso = selectedDateIso,
                        goals = goals,
                        totals = dayTotals,
                        dayLogs = dayLogs,
                        savedMeals = savedMeals,
                        supplements = supplements,
                        dayPillLogs = dayPillLogs,
                        currentDayWeight = currentDayWeight,
                        notesForDate = dayContextNotes.filter { it.coversDate(selectedDateIso) },
                        backgroundAiStatus = bgStatus,
                        onViewBackgroundAi = {
                            if (aiScanState.isAnalyzing) viewModel.bringScanToForeground()
                            if (menuCoachState.isAnalyzing) viewModel.bringMenuToForeground()
                        },
                        isAiConfigured = apiKey.isNotBlank(),
                        onAddContextNote = {
                            contextNoteToEdit = null
                            showContextNoteDialog = true
                        },
                        onEditContextNote = { note ->
                            contextNoteToEdit = note
                            showContextNoteDialog = true
                        },
                        onPreviousDay = { viewModel.previousDay() },
                        onNextDay = { viewModel.nextDay() },
                        onToday = { viewModel.goToToday() },
                        onScanClick = {
                            if (apiKey.isBlank()) {
                                missingServicePrompt = "AI Nutrition Scanner"
                            } else {
                                viewModel.openScanSheet()
                            }
                        },
                        onMenuCoachClick = {
                            if (apiKey.isBlank()) {
                                missingServicePrompt = "What Should I Order?"
                            } else {
                                viewModel.openMenuCoachSheet()
                            }
                        },
                        onQuickAddClick = {
                            initialSlotForAdd = MealSlot.LUNCH
                            showQuickAddDialog = true
                        },
                        onSearchPastFoodsClick = {
                            showPastFoodSearch = true
                        },
                        onManageStaplesClick = {
                            staplesSubTab = 0
                            selectedTab = 1
                        },
                        onNewStapleClick = {
                            stapleToEdit = null
                            showStapleEditorDialog = true
                        },
                        onLogStaple = { staple ->
                            viewModel.logStaple(staple)
                            Toast.makeText(context, "Added ${staple.name} to log", Toast.LENGTH_SHORT).show()
                        },
                        onTogglePillTaken = { pill ->
                            viewModel.togglePillTaken(pill, selectedDateIso)
                        },
                        onEditPillTakenTime = { logEntry, newTime ->
                            viewModel.updatePillTakenTime(logEntry.id, newTime)
                        },
                        onPillClick = { pill ->
                            pillToEdit = pill
                            showPillEditorDialog = true
                        },
                        onManagePillsClick = {
                            staplesSubTab = 1
                            selectedTab = 1
                        },
                        onAddSlotEntry = { slot ->
                            initialSlotForAdd = slot
                            showQuickAddDialog = true
                        },
                        onEntryClick = { entry ->
                            entryToEdit = entry
                        },
                        onMoveEntry = { entry, targetSlot ->
                            viewModel.moveEntrySlot(entry.id, targetSlot)
                            Toast.makeText(context, "Moved ${entry.name} to ${targetSlot.displayName}", Toast.LENGTH_SHORT).show()
                        },
                        onDuplicateEntry = { entry ->
                            entryToDuplicate = entry
                        },
                        onDeleteEntry = { entry ->
                            viewModel.deleteEntry(entry.id)
                        },
                        onWeightClick = {
                            weightLogToEdit = currentDayWeight
                            showWeightDialog = true
                        }
                    )
                }
                1 -> {
                    // TAB 1: STAPLES & PILLS
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = staplesSubTab == 0,
                                onClick = { staplesSubTab = 0 },
                                label = { Text("Staple Meals (${savedMeals.size})") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = staplesSubTab == 1,
                                onClick = { staplesSubTab = 1 },
                                label = { Text("Pills & Supplements (${supplements.size})") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (staplesSubTab == 0) {
                            StaplesManagementView(
                                savedMeals = savedMeals,
                                onNewStapleClick = {
                                    stapleToEdit = null
                                    showStapleEditorDialog = true
                                },
                                onEditStaple = { staple ->
                                    stapleToEdit = staple
                                    showStapleEditorDialog = true
                                },
                                onDeleteStaple = { staple ->
                                    stapleToDelete = staple
                                },
                                onTogglePin = { stapleId ->
                                    viewModel.togglePinnedStaple(stapleId)
                                },
                                onLogStapleToToday = { staple ->
                                    viewModel.logStaple(staple)
                                    Toast.makeText(context, "Added ${staple.name} to today's log", Toast.LENGTH_SHORT).show()
                                }
                            )
                        } else {
                            PillsManagementView(
                                supplements = supplements,
                                getMissedDates = { pill ->
                                    // Recomputed whenever allPillLogs or supplements change
                                    allPillLogs.let { viewModel.getMissedDatesForPill(pill) }
                                },
                                onNewPillClick = {
                                    pillToEdit = null
                                    showPillEditorDialog = true
                                },
                                onEditPill = { pill ->
                                    pillToEdit = pill
                                    showPillEditorDialog = true
                                },
                                onDeletePill = { pill ->
                                    pillToDelete = pill
                                },
                                onToggleNotification = { pill, enabled ->
                                    viewModel.saveSupplement(pill.copy(notificationsEnabled = enabled))
                                }
                            )
                        }
                    }
                }
                2 -> {
                    // TAB 2: WEIGHT & TRENDS
                    WeightAndTrendsView(
                        allWeightLogs = allWeightLogs,
                        latestWeight = latestWeight,
                        sevenDayAverageWeight = sevenDayAverageWeight,
                        weeklyWeightDelta = weeklyWeightDelta,
                        onLogWeightClick = {
                            weightLogToEdit = null
                            showWeightDialog = true
                        },
                        onEditWeight = { entry ->
                            weightLogToEdit = entry
                            showWeightDialog = true
                        },
                        onDeleteWeight = { entry ->
                            weightLogToDelete = entry
                        }
                    )
                }
            }
        }
    }

    // --- QUICK ADD / EDIT ENTRY DIALOG ---
    if (showQuickAddDialog || entryToEdit != null) {
        val isEditing = entryToEdit != null
        key(entryToEdit?.id ?: "new_entry_$initialSlotForAdd") {
            QuickAddFoodDialog(
                initialEntry = entryToEdit,
                initialMealSlot = entryToEdit?.mealSlot ?: initialSlotForAdd,
                onDismiss = {
                    showQuickAddDialog = false
                    entryToEdit = null
                },
                onSave = { name, cals, prot, carbs, fat, slot, note, saveAsStaple, ingredients ->
                    if (isEditing && entryToEdit != null) {
                        viewModel.updateEntry(
                            entryToEdit!!.copy(
                                name = name,
                                calories = cals,
                                proteinGrams = prot,
                                carbsGrams = carbs,
                                fatGrams = fat,
                                mealSlot = slot,
                                note = note,
                                ingredients = ingredients
                            )
                        )
                        if (entryToEdit!!.mealSlot != slot) {
                            Toast.makeText(context, "Moved $name to ${slot.displayName}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        viewModel.addManualEntry(
                            name = name,
                            calories = cals,
                            proteinGrams = prot,
                            carbsGrams = carbs,
                            fatGrams = fat,
                            mealSlot = slot,
                            note = note,
                            ingredients = ingredients
                        )
                    }

                    if (saveAsStaple) {
                        viewModel.saveMeal(
                            SavedMeal(
                                name = name,
                                calories = cals,
                                proteinGrams = prot,
                                carbsGrams = carbs,
                                fatGrams = fat,
                                servingDescription = note,
                                isPinnedStaple = true,
                                defaultMealSlot = slot,
                                ingredients = ingredients
                            )
                        )
                    }

                    showQuickAddDialog = false
                    entryToEdit = null
                }
            )
        }
    }

    // --- STAPLE EDITOR DIALOG ---
    if (showStapleEditorDialog) {
        StapleEditorDialog(
            initialStaple = stapleToEdit,
            onDismiss = { showStapleEditorDialog = false },
            onSave = { saved ->
                viewModel.saveMeal(saved)
                showStapleEditorDialog = false
            }
        )
    }

    // --- STAPLE DELETE CONFIRMATION ---
    stapleToDelete?.let { staple ->
        AlertDialog(
            onDismissRequest = { stapleToDelete = null },
            title = { Text("Delete Staple") },
            text = { Text("Are you sure you want to remove '${staple.name}' from your saved staples?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSavedMeal(staple.id)
                        stapleToDelete = null
                        Toast.makeText(context, "Deleted staple", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { stapleToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- PILL EDITOR DIALOG ---
    if (showPillEditorDialog) {
        PillEditorDialog(
            initialPill = pillToEdit,
            apiKey = apiKey,
            visionClient = visionClient,
            onDismiss = {
                showPillEditorDialog = false
                pillToEdit = null
            },
            onSave = { savedPill ->
                viewModel.saveSupplement(savedPill)
                showPillEditorDialog = false
                pillToEdit = null
                Toast.makeText(context, "Saved ${savedPill.name}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // --- PILL DELETE CONFIRMATION ---
    pillToDelete?.let { pill ->
        AlertDialog(
            onDismissRequest = { pillToDelete = null },
            title = { Text("Delete Pill / Supplement") },
            text = { Text("Are you sure you want to remove '${pill.name}' and cancel its reminders?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSupplement(pill.id)
                        pillToDelete = null
                        Toast.makeText(context, "Deleted ${pill.name}", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pillToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- DUPLICATE MEAL DIALOG ---
    entryToDuplicate?.let { sourceEntry ->
        DuplicateMealDialog(
            entry = sourceEntry,
            viewedDateIso = selectedDateIso,
            onDismiss = { entryToDuplicate = null },
            onConfirm = { targetDateIso, targetSlot ->
                viewModel.duplicateEntry(sourceEntry, targetDateIso, targetSlot)
                entryToDuplicate = null
                val todayIso = LocalDate.now().toString()
                val dateLabel = if (targetDateIso == todayIso) "Today" else targetDateIso
                Toast.makeText(context, "Copied ${sourceEntry.name} to $dateLabel (${targetSlot.displayName})", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // --- PAST FOODS SEARCH SHEET ---
    if (showPastFoodSearch) {
        PastFoodSearchSheet(
            allFoodLogs = allFoodLogs,
            targetDateIso = selectedDateIso,
            onDismiss = { showPastFoodSearch = false },
            onQuickDuplicate = { entry ->
                viewModel.duplicateEntry(entry, selectedDateIso, entry.mealSlot)
                val todayIso = LocalDate.now().toString()
                val dateLabel = if (selectedDateIso == todayIso) "Today" else selectedDateIso
                Toast.makeText(context, "Added ${entry.name} to $dateLabel (${entry.mealSlot.displayName})", Toast.LENGTH_SHORT).show()
            },
            onChooseDateAndDuplicate = { entry ->
                showPastFoodSearch = false
                entryToDuplicate = entry
            }
        )
    }

    // --- UNCONNECTED GEMINI AI PROMPT ---
    missingServicePrompt?.let { featureName ->
        AlertDialog(
            onDismissRequest = { missingServicePrompt = null },
            title = { Text("Gemini AI Not Connected") },
            text = {
                Text("To use $featureName, add your Gemini API key in Settings → AI Vision Scanner.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        missingServicePrompt = null
                        onNavigateToSettings()
                    }
                ) {
                    Text("Go to Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { missingServicePrompt = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCoachSheet) {
        GeminiCoachSheet(onDismiss = { showCoachSheet = false })
    }

    if (showContextNoteDialog) {
        DayContextNoteDialog(
            initialNote = contextNoteToEdit,
            defaultDateIso = selectedDateIso,
            onDismiss = {
                showContextNoteDialog = false
                contextNoteToEdit = null
            },
            onSave = { saved ->
                dayContextRepo.upsertNote(saved)
                showContextNoteDialog = false
                contextNoteToEdit = null
            },
            onDelete = contextNoteToEdit?.let { existing ->
                {
                    dayContextRepo.deleteNote(existing.id)
                    showContextNoteDialog = false
                    contextNoteToEdit = null
                }
            }
        )
    }

    // --- WEIGHT LOG / EDIT DIALOG ---
    if (showWeightDialog) {
        WeightLogDialog(
            initialEntry = weightLogToEdit,
            defaultDateIso = selectedDateIso,
            onDismiss = {
                showWeightDialog = false
                weightLogToEdit = null
            },
            onSave = { weight, unit, dateIso, note ->
                viewModel.logWeight(weight = weight, unit = unit, dateIso = dateIso, note = note)
                showWeightDialog = false
                weightLogToEdit = null
                Toast.makeText(context, "Logged weight: $weight ${unit.name.lowercase()}", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // --- WEIGHT ENTRY DELETE CONFIRMATION ---
    weightLogToDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { weightLogToDelete = null },
            title = { Text("Delete Weight Entry") },
            text = { Text("Are you sure you want to delete the weigh-in from ${entry.dateIso} (${entry.weight} ${entry.unit.name.lowercase()})?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteWeight(entry.id)
                        weightLogToDelete = null
                        Toast.makeText(context, "Deleted weigh-in", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { weightLogToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- PHOTO / TEXT SCAN SOURCE SHEET ---
    if (aiScanState.showSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissScanSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "AI Nutrition Scanner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add photos from your camera and gallery (dish, nutrition label, serving size) and/or describe what you ate in text.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Add Photos Row: Camera & Gallery (can be used multiple times & combined)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            startCameraCapture()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (aiScanState.selectedUris.isEmpty()) "Camera" else "Add Camera")
                    }

                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (aiScanState.selectedUris.isEmpty()) "Gallery" else "Add Gallery")
                    }
                }

                // Selected Photos Thumbnail Strip
                if (aiScanState.selectedUris.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Selected Photos (${aiScanState.selectedUris.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = { viewModel.clearScanUris() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Clear all", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(aiScanState.selectedUris, key = { it.toString() }) { uri ->
                                ScanPhotoThumbnail(
                                    uri = uri,
                                    onRemove = {
                                        viewModel.removeScanUri(uri)
                                    }
                                )
                            }
                        }

                        if (handScaleRef.hasAnyMeasurements()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FilterChip(
                                    selected = aiScanState.useHandScale,
                                    onClick = { viewModel.toggleScanHandScale() },
                                    leadingIcon = if (aiScanState.useHandScale) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    label = {
                                        val labelText = if (handScaleRef.handLengthCm > 0f) {
                                            "Hand scale ref (${HandScaleReference.formatCm(handScaleRef.handLengthCm)} cm)"
                                        } else {
                                            "Hand scale ref"
                                        }
                                        Text(labelText, style = MaterialTheme.typography.labelMedium)
                                    }
                                )
                                Text(
                                    text = if (aiScanState.useHandScale) "Active if hand in frame" else "Ignored",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = aiScanState.userNote,
                    onValueChange = { viewModel.updateScanUserNote(it) },
                    label = { Text("Food description or notes") },
                    placeholder = { Text("e.g. 2 fried eggs, 2 slices whole wheat toast, or extra details for photos...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )

                AnalysisModeSelector(
                    deepAnalysis = aiScanState.deepAnalysis,
                    onSelect = { viewModel.setScanDeepAnalysis(it) },
                    deepSubtitle = "Stronger model + detailed breakdown"
                )

                Button(
                    onClick = { viewModel.runAiAnalysis() },
                    enabled = aiScanState.selectedUris.isNotEmpty() || aiScanState.userNote.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    val btnText = when {
                        aiScanState.selectedUris.isEmpty() && aiScanState.userNote.isNotBlank() -> "Estimate from Description"
                        aiScanState.selectedUris.size == 1 -> "Analyze 1 Photo with AI"
                        aiScanState.selectedUris.size > 1 -> "Analyze ${aiScanState.selectedUris.size} Photos with AI"
                        else -> "Add Photos or Describe Food"
                    }
                    Text(btnText, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // --- SCAN PROGRESS DIALOG ---
    if (aiScanState.isAnalyzing && !aiScanState.backgroundMode) {
        AlertDialog(
            onDismissRequest = { viewModel.moveScanToBackground() },
            title = { Text(if (aiScanState.deepAnalysis) "Deep Analysis Running..." else "Estimating Nutrition...") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(34.dp))
                        Text(
                            text = aiScanState.statusText.ifBlank {
                                "Gemini is analyzing food & estimating calories and macros..."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "You can safely switch apps or tap Run in Background — we'll notify you when it's ready.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.moveScanToBackground() }) {
                    Text("Run in Background")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelScanAnalysis() }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- SCAN RESULT REVIEW SHEET ---
    aiScanState.scannedResult?.let { result ->
        ScanResultReviewDialog(
            result = result,
            isDeepAnalysis = aiScanState.deepAnalysis,
            isRefining = aiScanState.isRefining,
            followUpHistory = aiScanState.followUpHistory,
            canEscalateOrRefine = aiScanState.lastAnalyzedUris.isNotEmpty() || aiScanState.lastAnalyzedNote.isNotBlank(),
            onEscalateToDeep = { viewModel.escalateScanToDeepAnalysis() },
            onSendFollowUp = { msg -> viewModel.sendScanFollowUp(msg) },
            onDismiss = { viewModel.dismissScannedResult() },
            onConfirm = { name, cals, prot, carbs, fat, slot, note, portionMult, saveAsStaple ->
                viewModel.addManualEntry(
                    name = name,
                    calories = cals,
                    proteinGrams = prot,
                    carbsGrams = carbs,
                    fatGrams = fat,
                    mealSlot = slot,
                    note = note,
                    source = EntrySource.AI_SCAN,
                    ingredients = emptyList()
                )

                if (saveAsStaple) {
                    viewModel.saveMeal(
                        SavedMeal(
                            name = name,
                            calories = (cals / portionMult).toInt(),
                            proteinGrams = prot / portionMult,
                            carbsGrams = carbs / portionMult,
                            fatGrams = fat / portionMult,
                            servingDescription = note,
                            isPinnedStaple = true,
                            defaultMealSlot = slot,
                            ingredients = emptyList()
                        )
                    )
                }

                viewModel.dismissScannedResult()
                Toast.makeText(context, "Logged $name!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // --- SCAN ERROR DIALOG ---
    aiScanState.errorMessage?.let { errorMsg ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissScanError() },
            title = { Text("AI Scan Notice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(errorMsg)
                    if (aiScanState.lastAttemptWasDeep) {
                        OutlinedButton(
                            onClick = { viewModel.retryLastScan(forceFast = true) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Try Fast Mode Instead")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.retryLastScan(forceFast = false) }) {
                    Text("Retry")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissScanError() }) {
                    Text("Close")
                }
            }
        )
    }

    // --- MENU COACH BOTTOM SHEET ("WHAT SHOULD I ORDER?") ---
    if (menuCoachState.showSheet) {
        val remainingCal = (goals.calorieTarget - dayTotals.totalCalories).coerceAtLeast(0)
        val remainingProt = (goals.proteinTargetGrams - dayTotals.totalProtein).coerceAtLeast(0f).toInt()

        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissMenuCoachSheet() },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "What Should I Order?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = { viewModel.dismissMenuCoachSheet() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                // Goals & Budget Context Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Today's Budget Left",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "~$remainingCal kcal • ~${remainingProt}g protein",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = "Snap menu photos, pick from gallery, or type dishes/options you're considering. The coach gives you a concrete recommendation aligned with your goals.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Add Photos Row: Camera & Gallery
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            startMenuCameraCapture()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (menuCoachState.selectedUris.isEmpty()) "Menu Photo" else "Add Photo")
                    }

                    OutlinedButton(
                        onClick = {
                            menuGalleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (menuCoachState.selectedUris.isEmpty()) "Gallery" else "Add Gallery")
                    }
                }

                // Selected Photos Thumbnail Strip
                if (menuCoachState.selectedUris.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Menu Photos (${menuCoachState.selectedUris.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = { viewModel.clearMenuUris() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Clear all", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(menuCoachState.selectedUris, key = { it.toString() }) { uri ->
                                ScanPhotoThumbnail(
                                    uri = uri,
                                    onRemove = {
                                        viewModel.removeMenuUri(uri)
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = menuCoachState.userText,
                    onValueChange = { viewModel.updateMenuUserText(it) },
                    label = { Text("Menu options / cravings / questions") },
                    placeholder = { Text("e.g. Steakhouse with ribeye, grilled trout with veggies, or chicken burger. Want high protein without too many fats.") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )

                AnalysisModeSelector(
                    deepAnalysis = menuCoachState.deepAnalysis,
                    onSelect = { viewModel.setMenuDeepAnalysis(it) },
                    deepSubtitle = "Stronger model for nuanced menus"
                )

                Button(
                    onClick = { viewModel.runMenuAdviceAnalysis() },
                    enabled = menuCoachState.selectedUris.isNotEmpty() || menuCoachState.userText.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    val btnText = when {
                        menuCoachState.selectedUris.isEmpty() && menuCoachState.userText.isNotBlank() -> "Ask What to Order"
                        menuCoachState.selectedUris.size == 1 -> "Analyze Menu Photo with AI"
                        menuCoachState.selectedUris.size > 1 -> "Analyze ${menuCoachState.selectedUris.size} Menu Photos"
                        else -> "Add Photos or Menu Items"
                    }
                    Text(btnText, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // --- MENU ANALYSIS PROGRESS DIALOG ---
    if (menuCoachState.isAnalyzing && !menuCoachState.backgroundMode) {
        AlertDialog(
            onDismissRequest = { viewModel.moveMenuToBackground() },
            title = { Text("Consulting Menu Coach...") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(34.dp))
                        Text(
                            text = menuCoachState.statusText.ifBlank {
                                "Gemini is reviewing dishes against your goals and today's remaining targets..."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = "You can safely switch apps or tap Run in Background — we'll notify you when it's ready.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.moveMenuToBackground() }) {
                    Text("Run in Background")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelMenuAnalysis() }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- MENU ADVICE RESULT DIALOG ---
    menuCoachState.adviceResult?.let { advice ->
        MenuAdviceResultDialog(
            advice = advice,
            onDismiss = { viewModel.dismissMenuAdviceResult() }
        )
    }

    // --- MENU ERROR DIALOG ---
    menuCoachState.errorMessage?.let { errorMsg ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissMenuError() },
            title = { Text("Menu Coach Notice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(errorMsg)
                    if (menuCoachState.lastAttemptWasDeep && menuCoachState.canRetry) {
                        OutlinedButton(
                            onClick = { viewModel.retryLastMenuAdvice(forceFast = true) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Try Fast Mode Instead")
                        }
                    }
                }
            },
            confirmButton = {
                if (menuCoachState.canRetry) {
                    Button(onClick = { viewModel.retryLastMenuAdvice(forceFast = false) }) {
                        Text("Retry")
                    }
                } else {
                    Button(onClick = { viewModel.dismissMenuError() }) {
                        Text("OK")
                    }
                }
            },
            dismissButton = {
                if (menuCoachState.canRetry) {
                    TextButton(onClick = { viewModel.dismissMenuError() }) {
                        Text("Close")
                    }
                }
            }
        )
    }
}

@Composable
private fun MenuAdviceResultDialog(
    advice: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.RestaurantMenu,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Menu Coach Recommendation",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                SelectionContainer {
                    Text(
                        text = advice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got It")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = {
                    clipboardManager.setText(AnnotatedString(advice))
                    Toast.makeText(context, "Copied recommendation to clipboard", Toast.LENGTH_SHORT).show()
                }
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy")
            }
        }
    )
}

@Composable
private fun ScanPhotoThumbnail(
    uri: Uri,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val bitmap = remember(uri) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            var sampleSize = 1
            while (boundsOpts.outWidth / (sampleSize * 2) >= 240 &&
                boundsOpts.outHeight / (sampleSize * 2) >= 240
            ) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        } catch (_: Exception) {
            null
        }
    }

    Box(
        modifier = Modifier
            .size(84.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.Center)
            )
        }

        Surface(
            onClick = onRemove,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(22.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove photo",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// -------------------------------------------------------------------------
// TAB 0: DAILY LOG VIEW
// -------------------------------------------------------------------------
@Composable
private fun DailyLogView(
    selectedDateIso: String,
    goals: NutritionGoals,
    totals: DayNutritionTotals,
    dayLogs: List<FoodLogEntry>,
    savedMeals: List<SavedMeal>,
    supplements: List<SupplementPill>,
    dayPillLogs: List<PillLogEntry>,
    currentDayWeight: WeightLogEntry?,
    notesForDate: List<DayContextNote>,
    backgroundAiStatus: String?,
    onViewBackgroundAi: () -> Unit,
    isAiConfigured: Boolean,
    onAddContextNote: () -> Unit,
    onEditContextNote: (DayContextNote) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onToday: () -> Unit,
    onScanClick: () -> Unit,
    onMenuCoachClick: () -> Unit,
    onQuickAddClick: () -> Unit,
    onSearchPastFoodsClick: () -> Unit,
    onManageStaplesClick: () -> Unit,
    onNewStapleClick: () -> Unit,
    onLogStaple: (SavedMeal) -> Unit,
    onTogglePillTaken: (SupplementPill) -> Unit,
    onEditPillTakenTime: (PillLogEntry, String) -> Unit,
    onPillClick: (SupplementPill) -> Unit,
    onManagePillsClick: () -> Unit,
    onAddSlotEntry: (MealSlot) -> Unit,
    onEntryClick: (FoodLogEntry) -> Unit,
    onMoveEntry: (FoodLogEntry, MealSlot) -> Unit,
    onDuplicateEntry: (FoodLogEntry) -> Unit,
    onDeleteEntry: (FoodLogEntry) -> Unit,
    onWeightClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- DATE STRIP ---
        DateNavigationStrip(
            selectedDateIso = selectedDateIso,
            onPrevious = onPreviousDay,
            onNext = onNextDay,
            onToday = onToday,
            onAddContextNote = onAddContextNote
        )

        // --- DAY / RANGE CONTEXT BANNER (shown only when a note covers this date) ---
        if (notesForDate.isNotEmpty()) {
            DayContextBannerCard(
                notes = notesForDate,
                onNoteClick = onEditContextNote
            )
        }

        // --- BACKGROUND AI ANALYSIS STATUS BANNER ---
        if (!backgroundAiStatus.isNullOrBlank()) {
            Surface(
                onClick = onViewBackgroundAi,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = backgroundAiStatus,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "View",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // --- UNIFIED SUMMARY CARD (CALORIES + MACROS + WEIGHT PILL) ---
        UnifiedDailySummaryCard(
            goals = goals,
            totals = totals,
            currentDayWeight = currentDayWeight,
            onWeightClick = onWeightClick
        )

        // --- 3 CLEAN ACTION BUTTONS (AI SCAN, MENU COACH & QUICK ADD) ---
        val disabledTonalColors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onScanClick,
                colors = if (isAiConfigured) ButtonDefaults.filledTonalButtonColors() else disabledTonalColors,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("AI Scan", maxLines = 1, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
            }

            FilledTonalButton(
                onClick = onMenuCoachClick,
                colors = if (isAiConfigured) ButtonDefaults.filledTonalButtonColors() else disabledTonalColors,
                modifier = Modifier.weight(1.2f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.RestaurantMenu, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("What to Order", maxLines = 1, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
            }

            Button(
                onClick = onQuickAddClick,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Quick Add", maxLines = 1, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
            }
        }

        // --- QUICK STAPLES CAROUSEL (1-TAP PILLS) ---
        val pinnedStaples = savedMeals.filter { it.isPinnedStaple }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Staples",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(
                    onClick = onManageStaplesClick,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text("Manage All (${savedMeals.size})", style = MaterialTheme.typography.labelMedium)
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(pinnedStaples, key = { it.id }) { staple ->
                    AssistChip(
                        onClick = { onLogStaple(staple) },
                        label = { Text("+ ${staple.name} · ${staple.calories}") }
                    )
                }
                item {
                    AssistChip(
                        onClick = onNewStapleClick,
                        label = { Text("+ New Staple") }
                    )
                }
            }
        }

        // --- PILLS & SUPPLEMENTS CARD ---
        PillsDailyLogCard(
            selectedDateIso = selectedDateIso,
            supplements = supplements,
            dayPillLogs = dayPillLogs,
            onToggleTaken = onTogglePillTaken,
            onEditTakenTime = onEditPillTakenTime,
            onPillClick = onPillClick,
            onManagePillsClick = onManagePillsClick
        )

        // --- TODAY'S LOG (BY MEAL SLOT) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Log",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = onSearchPastFoodsClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Search Past", style = MaterialTheme.typography.labelMedium)
            }
        }

        MealSlot.entries.forEach { slot ->
            val entriesForSlot = dayLogs.filter { it.mealSlot == slot }
            MealSlotCard(
                slot = slot,
                entries = entriesForSlot,
                onAddClick = { onAddSlotEntry(slot) },
                onEntryClick = onEntryClick,
                onMoveEntry = onMoveEntry,
                onDuplicateEntry = onDuplicateEntry,
                onDeleteEntry = onDeleteEntry
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// -------------------------------------------------------------------------
// UNIFIED DAILY SUMMARY CARD
// -------------------------------------------------------------------------
@Composable
private fun UnifiedDailySummaryCard(
    goals: NutritionGoals,
    totals: DayNutritionTotals,
    currentDayWeight: WeightLogEntry?,
    onWeightClick: () -> Unit
) {
    val calRemaining = (goals.calorieTarget - totals.totalCalories).coerceAtLeast(0)
    val calProgress = (totals.totalCalories.toFloat() / goals.calorieTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.cadenceColors.surfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Calories Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Calories",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${totals.totalCalories}",
                        style = MaterialTheme.typography.headlineLarge.merge(MonoNumberBoldStyle)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$calRemaining kcal remaining",
                        style = MaterialTheme.typography.titleSmall.merge(MonoNumberBoldStyle),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Goal: ${goals.calorieTarget} kcal",
                        style = MaterialTheme.typography.bodySmall.merge(MonoNumberStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { calProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            // 3 Macro Bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MacroColumnItem(
                    label = "Protein",
                    current = totals.totalProtein,
                    target = goals.proteinTargetGrams,
                    unit = "g",
                    color = MaterialTheme.cadenceColors.macroProtein,
                    modifier = Modifier.weight(1f)
                )
                MacroColumnItem(
                    label = "Carbs",
                    current = totals.totalCarbs,
                    target = goals.carbsTargetGrams,
                    unit = "g",
                    color = MaterialTheme.cadenceColors.macroCarbs,
                    modifier = Modifier.weight(1f)
                )
                MacroColumnItem(
                    label = "Fat",
                    current = totals.totalFat,
                    target = goals.fatTargetGrams,
                    unit = "g",
                    color = MaterialTheme.cadenceColors.macroFat,
                    modifier = Modifier.weight(1f)
                )
            }

            // Daily Weight Pill Row
            Surface(
                onClick = onWeightClick,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.cadenceColors.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MonitorWeight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        if (currentDayWeight != null) {
                            Text(
                                text = "Weight: ${currentDayWeight.weight} ${currentDayWeight.unit.name.lowercase()}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (currentDayWeight.note.isNotBlank()) {
                                Text(
                                    text = " • ${currentDayWeight.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = "+ Log Weight for this day",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = if (currentDayWeight != null) Icons.Default.Edit else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// TAB 1: STAPLES MANAGEMENT VIEW
// -------------------------------------------------------------------------
@Composable
private fun StaplesManagementView(
    savedMeals: List<SavedMeal>,
    onNewStapleClick: () -> Unit,
    onEditStaple: (SavedMeal) -> Unit,
    onDeleteStaple: (SavedMeal) -> Unit,
    onTogglePin: (String) -> Unit,
    onLogStapleToToday: (SavedMeal) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(savedMeals, searchQuery) {
        if (searchQuery.isBlank()) savedMeals
        else savedMeals.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.servingDescription.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search saved staples...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // Header with count & Add button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Saved Meals (${filtered.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = onNewStapleClick,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Staple")
            }
        }

        if (filtered.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (searchQuery.isNotBlank()) "No staples match '$searchQuery'" else "No saved staples yet",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Save your regular foods (like Overnight Oats or Protein Alfajor) for fast 1-tap logging.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { staple ->
                    StapleManagementCard(
                        staple = staple,
                        onLogToToday = { onLogStapleToToday(staple) },
                        onTogglePin = { onTogglePin(staple.id) },
                        onEdit = { onEditStaple(staple) },
                        onDelete = { onDeleteStaple(staple) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StapleManagementCard(
    staple: SavedMeal,
    onLogToToday: () -> Unit,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showIngredients by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.cadenceColors.surfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = staple.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onTogglePin, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (staple.isPinnedStaple) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Pin to 1-tap list",
                        tint = if (staple.isPinnedStaple) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "${staple.totalCalories} kcal • ${staple.totalProtein.toInt()}g P • ${staple.totalCarbs.toInt()}g C • ${staple.totalFat.toInt()}g F",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            if (staple.servingDescription.isNotBlank()) {
                Text(
                    text = "${staple.servingDescription} • Default: ${staple.defaultMealSlot.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Expandable Ingredients Breakdown
            if (staple.ingredients.isNotEmpty()) {
                Surface(
                    onClick = { showIngredients = !showIngredients },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${staple.ingredients.size} Ingredients",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = if (showIngredients) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (showIngredients) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        staple.ingredients.forEach { ing ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "• ${ing.name}${if (ing.amountDescription.isNotBlank()) " (${ing.amountDescription})" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${ing.calories} kcal | ${ing.proteinGrams.toInt()}g P",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onLogToToday,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log to Today")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// TAB 2: WEIGHT & TRENDS VIEW
// -------------------------------------------------------------------------
@Composable
private fun WeightAndTrendsView(
    allWeightLogs: List<WeightLogEntry>,
    latestWeight: WeightLogEntry?,
    sevenDayAverageWeight: Float?,
    weeklyWeightDelta: Float?,
    onLogWeightClick: () -> Unit,
    onEditWeight: (WeightLogEntry) -> Unit,
    onDeleteWeight: (WeightLogEntry) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top 3 Metric Cards: Latest | 7-Day Avg | Weekly Delta
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Latest
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("Latest", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = latestWeight?.let { "${it.weight} ${it.unit.name.lowercase()}" } ?: "—",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = latestWeight?.let { formatWeightDate(it.dateIso) } ?: "No logs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // 7-Day Average
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("7-Day Avg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = sevenDayAverageWeight?.let { String.format(Locale.US, "%.1f", it) + " ${latestWeight?.unit?.name?.lowercase() ?: "kg"}" } ?: "—",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Moving avg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Weekly Trend
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    val delta = weeklyWeightDelta
                    val deltaText = if (delta != null) {
                        val abs = String.format(Locale.US, "%.1f", kotlin.math.abs(delta))
                        if (delta < -0.05f) "▼ -$abs"
                        else if (delta > 0.05f) "▲ +$abs"
                        else "0.0 kg"
                    } else "—"

                    val deltaColor = if (delta != null) {
                        if (delta < -0.05f) Color(0xFF4CAF50)
                        else if (delta > 0.05f) Color(0xFFFF9800)
                        else MaterialTheme.colorScheme.primary
                    } else MaterialTheme.colorScheme.onSurfaceVariant

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("Weekly Trend", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = deltaColor
                        )
                        Text("vs prior week", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // 2. Weight Trend Chart Card (Interactive Line Graph)
        item {
            WeightTrendChartCard(allLogs = allWeightLogs)
        }

        // 3. Full width Log Bodyweight Button
        item {
            Button(
                onClick = onLogWeightClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log Bodyweight")
            }
        }

        // 4. Weight History Section Header
        item {
            Text(
                text = "Weight History (${allWeightLogs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // 5. Weight History Items / Empty State
        if (allWeightLogs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonitorWeight,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "No weigh-ins logged yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Regular daily or weekly weigh-ins will calculate your 7-day moving average and trend.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(allWeightLogs, key = { it.id }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formatWeightDate(entry.dateIso),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (entry.note.isNotBlank()) {
                                Text(
                                    text = entry.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${entry.weight} ${entry.unit.name.lowercase()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { onEditWeight(entry) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { onDeleteWeight(entry) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// -------------------------------------------------------------------------
// WEIGHT TREND CHART CARD (CANVAS LINE GRAPH WITH 7-DAY MOVING AVERAGE)
// -------------------------------------------------------------------------
private enum class WeightChartRange(val label: String, val days: Long?) {
    ONE_MONTH("1M", 30L),
    THREE_MONTHS("3M", 90L),
    ALL("All", null)
}

private data class ChartPoint(
    val entry: WeightLogEntry,
    val date: LocalDate,
    val weight: Float,
    val movingAverage: Float?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeightTrendChartCard(
    allLogs: List<WeightLogEntry>,
    modifier: Modifier = Modifier
) {
    var selectedRange by remember { mutableStateOf(WeightChartRange.ONE_MONTH) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val cutoffDate = remember(selectedRange) {
        selectedRange.days?.let { days ->
            LocalDate.now().minusDays(days).toString()
        }
    }

    val sortedLogs = remember(allLogs) {
        allLogs.sortedBy { it.dateIso }
    }

    val chartPoints = remember(sortedLogs, cutoffDate) {
        val windowed = if (cutoffDate != null) {
            sortedLogs.filter { it.dateIso >= cutoffDate }
        } else {
            sortedLogs
        }

        windowed.map { currentLog ->
            val currentDate = runCatching { LocalDate.parse(currentLog.dateIso) }.getOrNull() ?: LocalDate.now()
            val window = sortedLogs.filter {
                val d = runCatching { LocalDate.parse(it.dateIso) }.getOrNull()
                d != null && !d.isAfter(currentDate) && !d.isBefore(currentDate.minusDays(6))
            }
            val avg = if (window.isNotEmpty()) window.map { it.weight }.average().toFloat() else null
            ChartPoint(
                entry = currentLog,
                date = currentDate,
                weight = currentLog.weight,
                movingAverage = avg
            )
        }
    }

    // Reset inspection index when chart points list changes
    LaunchedEffect(chartPoints.size) {
        selectedIndex = null
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Title & Range Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weight Trend",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    WeightChartRange.entries.forEach { r ->
                        FilterChip(
                            selected = selectedRange == r,
                            onClick = { selectedRange = r },
                            label = { Text(r.label, fontSize = 12.sp) },
                            modifier = Modifier.height(28.dp)
                        )
                    }
                }
            }

            // Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Daily Weight",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(3.dp)
                            .background(Color(0xFFFFA726), RoundedCornerShape(1.dp))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "7-Day Avg",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (chartPoints.size < 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (allLogs.isEmpty()) "Log at least 2 weigh-ins to plot your weight graph"
                            else "Not enough weigh-ins in this time window",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Interactive inspection pill
                val inspected = selectedIndex?.let { chartPoints.getOrNull(it) }
                if (inspected != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatWeightDate(inspected.entry.dateIso),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${inspected.weight} ${inspected.entry.unit.name.lowercase()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                inspected.movingAverage?.let { avg ->
                                    Text(
                                        text = " (7d: ${String.format(Locale.US, "%.1f", avg)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = { selectedIndex = null },
                                    modifier = Modifier.size(18.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Range bounds calculation
                val allWeights = chartPoints.map { it.weight } + chartPoints.mapNotNull { it.movingAverage }
                val rawMin = allWeights.minOrNull() ?: 70f
                val rawMax = allWeights.maxOrNull() ?: 75f
                val padding = ((rawMax - rawMin) * 0.15f).coerceAtLeast(1.0f)
                val minY = rawMin - padding
                val maxY = rawMax + padding
                val rangeY = (maxY - minY).coerceAtLeast(1f)

                val primaryColor = MaterialTheme.colorScheme.primary
                val surfaceColor = MaterialTheme.colorScheme.surface
                val outlineColor = MaterialTheme.colorScheme.outlineVariant
                val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
                val density = LocalDensity.current

                val textPaint = remember(onSurfaceVariant) {
                    Paint().apply {
                        color = onSurfaceVariant.toArgb()
                        isAntiAlias = true
                        textSize = with(density) { 10.sp.toPx() }
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    }
                }

                val dayMonthFormatter = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .pointerInput(chartPoints) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val leftP = 8.dp.toPx()
                                    val rightP = 44.dp.toPx()
                                    val w = (size.width - leftP - rightP).coerceAtLeast(1f)
                                    val minE = chartPoints.first().date.toEpochDay()
                                    val maxE = chartPoints.last().date.toEpochDay()
                                    val span = (maxE - minE).coerceAtLeast(1L)
                                    selectedIndex = chartPoints.indices.minByOrNull { i ->
                                        val frac = (chartPoints[i].date.toEpochDay() - minE).toFloat() / span
                                        val px = leftP + frac * w
                                        kotlin.math.abs(px - offset.x)
                                    }
                                },
                                onDrag = { change, _ ->
                                    val leftP = 8.dp.toPx()
                                    val rightP = 44.dp.toPx()
                                    val w = (size.width - leftP - rightP).coerceAtLeast(1f)
                                    val minE = chartPoints.first().date.toEpochDay()
                                    val maxE = chartPoints.last().date.toEpochDay()
                                    val span = (maxE - minE).coerceAtLeast(1L)
                                    selectedIndex = chartPoints.indices.minByOrNull { i ->
                                        val frac = (chartPoints[i].date.toEpochDay() - minE).toFloat() / span
                                        val px = leftP + frac * w
                                        kotlin.math.abs(px - change.position.x)
                                    }
                                }
                            )
                        }
                ) {
                    val leftPadding = 8.dp.toPx()
                    val rightPadding = 44.dp.toPx()
                    val topPadding = 12.dp.toPx()
                    val bottomPadding = 20.dp.toPx()

                    val chartWidth = (size.width - leftPadding - rightPadding).coerceAtLeast(1f)
                    val chartHeight = (size.height - topPadding - bottomPadding).coerceAtLeast(1f)

                    val minEpoch = chartPoints.first().date.toEpochDay()
                    val maxEpoch = chartPoints.last().date.toEpochDay()
                    val epochSpan = (maxEpoch - minEpoch).coerceAtLeast(1L)

                    fun getPointX(date: LocalDate): Float {
                        if (epochSpan == 0L || chartPoints.size <= 1) {
                            return leftPadding + chartWidth / 2f
                        }
                        val fraction = (date.toEpochDay() - minEpoch).toFloat() / epochSpan
                        return leftPadding + fraction * chartWidth
                    }

                    fun getPointY(weight: Float): Float {
                        val fraction = ((weight - minY) / rangeY).coerceIn(0f, 1f)
                        return topPadding + (1f - fraction) * chartHeight
                    }

                    // 1. Horizontal Reference Grid Lines (3 lines: min, mid, max)
                    textPaint.textAlign = Paint.Align.LEFT
                    for (step in 0..2) {
                        val refWeight = minY + rangeY * (step / 2f)
                        val refY = getPointY(refWeight)

                        // Grid line
                        drawLine(
                            color = outlineColor.copy(alpha = 0.35f),
                            start = Offset(leftPadding, refY),
                            end = Offset(leftPadding + chartWidth, refY),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )

                        // Y-axis label
                        drawContext.canvas.nativeCanvas.drawText(
                            String.format(Locale.US, "%.1f", refWeight),
                            leftPadding + chartWidth + 6.dp.toPx(),
                            refY + 4f,
                            textPaint
                        )
                    }

                    // 2. Date Labels on Bottom X-axis
                    val labelY = size.height - 2.dp.toPx()
                    // First date (align left)
                    textPaint.textAlign = Paint.Align.LEFT
                    drawContext.canvas.nativeCanvas.drawText(
                        chartPoints.first().date.format(dayMonthFormatter),
                        leftPadding,
                        labelY,
                        textPaint
                    )

                    // Last date (align right)
                    textPaint.textAlign = Paint.Align.RIGHT
                    drawContext.canvas.nativeCanvas.drawText(
                        chartPoints.last().date.format(dayMonthFormatter),
                        leftPadding + chartWidth,
                        labelY,
                        textPaint
                    )

                    // Middle date if epochSpan >= 14
                    if (epochSpan >= 14L && chartPoints.size >= 3) {
                        textPaint.textAlign = Paint.Align.CENTER
                        val midPoint = chartPoints[chartPoints.size / 2]
                        drawContext.canvas.nativeCanvas.drawText(
                            midPoint.date.format(dayMonthFormatter),
                            getPointX(midPoint.date),
                            labelY,
                            textPaint
                        )
                    }

                    // 3. Daily Weight Curve + Gradient Fill
                    val linePath = Path()
                    val areaPath = Path()

                    chartPoints.forEachIndexed { i, p ->
                        val px = getPointX(p.date)
                        val py = getPointY(p.weight)
                        if (i == 0) {
                            linePath.moveTo(px, py)
                            areaPath.moveTo(px, topPadding + chartHeight)
                            areaPath.lineTo(px, py)
                        } else {
                            linePath.lineTo(px, py)
                            areaPath.lineTo(px, py)
                        }
                    }

                    val lastPx = getPointX(chartPoints.last().date)
                    areaPath.lineTo(lastPx, topPadding + chartHeight)
                    areaPath.close()

                    // Gradient under line
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent),
                            startY = topPadding,
                            endY = topPadding + chartHeight
                        )
                    )

                    // Main weight line
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // 4. 7-Day Moving Average Line (dashed amber line)
                    val avgPoints = chartPoints.filter { it.movingAverage != null }
                    if (avgPoints.size >= 2) {
                        val avgPath = Path()
                        avgPoints.forEachIndexed { i, p ->
                            val px = getPointX(p.date)
                            val py = getPointY(p.movingAverage!!)
                            if (i == 0) avgPath.moveTo(px, py) else avgPath.lineTo(px, py)
                        }
                        drawPath(
                            path = avgPath,
                            color = Color(0xFFFFA726),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f),
                                cap = StrokeCap.Round
                            )
                        )
                    }

                    // 5. Data Points (Circles)
                    chartPoints.forEach { p ->
                        val px = getPointX(p.date)
                        val py = getPointY(p.weight)
                        drawCircle(color = surfaceColor, radius = 4.5.dp.toPx(), center = Offset(px, py))
                        drawCircle(color = primaryColor, radius = 3.dp.toPx(), center = Offset(px, py))
                    }

                    // 6. Selected Point Indicator
                    if (selectedIndex != null && selectedIndex!! in chartPoints.indices) {
                        val sel = chartPoints[selectedIndex!!]
                        val sx = getPointX(sel.date)
                        val sy = getPointY(sel.weight)

                        // Vertical highlight line
                        drawLine(
                            color = primaryColor.copy(alpha = 0.6f),
                            start = Offset(sx, topPadding),
                            end = Offset(sx, topPadding + chartHeight),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                        )

                        // Highlight halo
                        drawCircle(color = primaryColor.copy(alpha = 0.25f), radius = 10.dp.toPx(), center = Offset(sx, sy))
                        drawCircle(color = primaryColor, radius = 5.dp.toPx(), center = Offset(sx, sy))
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// WEIGHT LOG DIALOG
// -------------------------------------------------------------------------
@Composable
private fun WeightLogDialog(
    initialEntry: WeightLogEntry?,
    defaultDateIso: String,
    onDismiss: () -> Unit,
    onSave: (weight: Float, unit: WeightUnit, dateIso: String, note: String) -> Unit
) {
    var weightText by remember { mutableStateOf(initialEntry?.weight?.toString() ?: "") }
    var selectedUnit by remember { mutableStateOf(initialEntry?.unit ?: WeightUnit.KG) }
    var dateIso by remember { mutableStateOf(initialEntry?.dateIso ?: defaultDateIso) }
    var note by remember { mutableStateOf(initialEntry?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialEntry == null) "Log Bodyweight" else "Edit Bodyweight") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight") },
                        placeholder = { Text("e.g. 76.4") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(
                            selected = selectedUnit == WeightUnit.KG,
                            onClick = { selectedUnit = WeightUnit.KG },
                            label = { Text("kg") }
                        )
                        FilterChip(
                            selected = selectedUnit == WeightUnit.LBS,
                            onClick = { selectedUnit = WeightUnit.LBS },
                            label = { Text("lbs") }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("e.g. Morning, fasted") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightText.toFloatOrNull()
                    if (w != null && w > 0f && dateIso.isNotBlank()) {
                        onSave(w, selectedUnit, dateIso.trim(), note.trim())
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// -------------------------------------------------------------------------
// DATE NAVIGATION STRIP
// -------------------------------------------------------------------------
@Composable
private fun DateNavigationStrip(
    selectedDateIso: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onAddContextNote: () -> Unit
) {
    val selectedDate = remember(selectedDateIso) {
        runCatching { LocalDate.parse(selectedDateIso) }.getOrDefault(LocalDate.now())
    }
    val today = remember { LocalDate.now() }

    val displayText = remember(selectedDate) {
        when (selectedDate) {
            today -> "Today, ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))}"
            today.minusDays(1) -> "Yesterday, ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))}"
            today.plusDays(1) -> "Tomorrow, ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))}"
            else -> selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.cadenceColors.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPrevious) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Day")
            }

            Surface(
                onClick = onToday,
                shape = RoundedCornerShape(16.dp),
                color = if (selectedDate == today) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
            ) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onAddContextNote,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EventNote,
                        contentDescription = "Add day or range context note",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Day")
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// HELPER: DATE FORMATTING FOR WEIGHT
// -------------------------------------------------------------------------
private fun formatWeightDate(dateIso: String): String {
    val date = runCatching { LocalDate.parse(dateIso) }.getOrNull() ?: return dateIso
    val today = LocalDate.now()
    return when (date) {
        today -> "Today (${date.format(DateTimeFormatter.ofPattern("MMM d"))})"
        today.minusDays(1) -> "Yesterday (${date.format(DateTimeFormatter.ofPattern("MMM d"))})"
        else -> date.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    }
}

@Composable
private fun MacroColumnItem(
    label: String,
    current: Float,
    target: Float,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = (current / target.coerceAtLeast(1f)).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .background(MaterialTheme.cadenceColors.surfaceContainerLowest, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${current.toInt()}",
                style = MaterialTheme.typography.titleMedium.merge(MonoNumberBoldStyle)
            )
            Text(
                text = "/${target.toInt()}$unit",
                style = MaterialTheme.typography.bodySmall.merge(MonoNumberStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 1.dp)
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = color.copy(alpha = 0.2f),
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

// -------------------------------------------------------------------------
// MEAL SLOT CARD
// -------------------------------------------------------------------------
@Composable
private fun MealSlotCard(
    slot: MealSlot,
    entries: List<FoodLogEntry>,
    onAddClick: () -> Unit,
    onEntryClick: (FoodLogEntry) -> Unit,
    onMoveEntry: (FoodLogEntry, MealSlot) -> Unit,
    onDuplicateEntry: (FoodLogEntry) -> Unit,
    onDeleteEntry: (FoodLogEntry) -> Unit
) {
    val totalCals = entries.sumOf { it.totalCalories }
    val totalProt = entries.sumOf { it.totalProtein.toDouble() }.toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.cadenceColors.surfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = slot.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (entries.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "• $totalCals kcal | ${totalProt}g P",
                            style = MaterialTheme.typography.labelMedium.merge(MonoNumberStyle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add to ${slot.displayName}")
                }
            }

            if (entries.isEmpty()) {
                Text(
                    text = "No meals logged",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                entries.forEach { entry ->
                    FoodEntryRow(
                        entry = entry,
                        onClick = { onEntryClick(entry) },
                        onMove = { targetSlot -> onMoveEntry(entry, targetSlot) },
                        onDuplicate = { onDuplicateEntry(entry) },
                        onDelete = { onDeleteEntry(entry) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FoodEntryRow(
    entry: FoodLogEntry,
    onClick: () -> Unit,
    onMove: (MealSlot) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var showMoveMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showMoveMenu = true }
            )
            .background(MaterialTheme.cadenceColors.surfaceContainerLowest)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (entry.portionMultiplier != 1.0f) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(${entry.portionMultiplier}x)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (entry.source == EntrySource.AI_SCAN) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = "AI",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                if (entry.ingredients.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${entry.ingredients.size} ingr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Text(
                text = "${entry.totalCalories} kcal • ${entry.totalProtein.toInt()}g P • ${entry.totalCarbs.toInt()}g C • ${entry.totalFat.toInt()}g F",
                style = MaterialTheme.typography.bodySmall.merge(MonoNumberStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (entry.note.isNotBlank()) {
                Text(
                    text = entry.note,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onDuplicate,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Duplicate meal",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box {
                IconButton(
                    onClick = { showMoveMenu = true },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Move meal to another box",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                DropdownMenu(
                    expanded = showMoveMenu,
                    onDismissRequest = { showMoveMenu = false }
                ) {
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        text = { Text("Duplicate to Today / Date...", fontWeight = FontWeight.Medium) },
                        onClick = {
                            showMoveMenu = false
                            onDuplicate()
                        }
                    )
                    HorizontalDivider()
                    Text(
                        text = "Move to...",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                    MealSlot.entries.forEach { targetSlot ->
                        val isCurrent = targetSlot == entry.mealSlot
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isCurrent) "${targetSlot.displayName} (current)" else targetSlot.displayName,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            enabled = !isCurrent,
                            onClick = {
                                showMoveMenu = false
                                onMove(targetSlot)
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Delete",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DuplicateMealDialog(
    entry: FoodLogEntry,
    viewedDateIso: String,
    onDismiss: () -> Unit,
    onConfirm: (targetDateIso: String, targetSlot: MealSlot) -> Unit
) {
    val todayIso = remember { LocalDate.now().toString() }
    var targetDateIso by remember { mutableStateOf(todayIso) }
    var targetSlot by remember { mutableStateOf(entry.mealSlot) }
    var showDatePicker by remember { mutableStateOf(false) }

    val formattedDate = remember(targetDateIso, todayIso) {
        if (targetDateIso == todayIso) {
            "Today ($todayIso)"
        } else {
            runCatching {
                LocalDate.parse(targetDateIso).format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault()))
            }.getOrDefault(targetDateIso)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Duplicate Meal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Copy \"${entry.name}\" (${entry.totalCalories} kcal) without modifying the original entry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Copy to Date: $formattedDate",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = targetDateIso == todayIso,
                        onClick = { targetDateIso = todayIso },
                        label = { Text("Today") }
                    )
                    if (viewedDateIso != todayIso) {
                        FilterChip(
                            selected = targetDateIso == viewedDateIso,
                            onClick = { targetDateIso = viewedDateIso },
                            label = { Text("Viewed Day") }
                        )
                    }
                    FilterChip(
                        selected = targetDateIso != todayIso && targetDateIso != viewedDateIso,
                        onClick = { showDatePicker = true },
                        label = { Text("Pick Date...") }
                    )
                }

                Text(
                    text = "Meal Slot",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = targetSlot == slot,
                            onClick = { targetSlot = slot },
                            label = { Text(slot.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(targetDateIso, targetSlot) }) {
                Text("Copy Meal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showDatePicker) {
        val initialMillis = remember(targetDateIso) {
            runCatching { LocalDate.parse(targetDateIso) }.getOrDefault(LocalDate.now())
                .toEpochDay() * 24L * 60L * 60L * 1000L
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            targetDateIso = LocalDate.ofEpochDay(millis / (24L * 60L * 60L * 1000L)).toString()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private data class PastFoodGroupKey(
    val normalizedName: String,
    val calories: Int,
    val proteinInt: Int,
    val carbsInt: Int,
    val fatInt: Int
)

private data class PastFoodSearchItem(
    val latestEntry: FoodLogEntry,
    val occurrences: Int
)

private val COMBINING_DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

private fun String.normalizeForSearch(): String {
    val decomposed = Normalizer.normalize(this, Normalizer.Form.NFD)
    return COMBINING_DIACRITICS_REGEX.replace(decomposed, "").lowercase(Locale.ROOT)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PastFoodSearchSheet(
    allFoodLogs: List<FoodLogEntry>,
    targetDateIso: String,
    onDismiss: () -> Unit,
    onQuickDuplicate: (FoodLogEntry) -> Unit,
    onChooseDateAndDuplicate: (FoodLogEntry) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSlotFilter by remember { mutableStateOf<MealSlot?>(null) }

    val targetLabel = remember(targetDateIso) {
        if (targetDateIso == LocalDate.now().toString()) "Today" else formatWeightDate(targetDateIso)
    }

    val filteredItems = remember(allFoodLogs, searchQuery, selectedSlotFilter) {
        val normalizedQuery = searchQuery.trim().normalizeForSearch()
        allFoodLogs
            .asSequence()
            .filter { entry -> selectedSlotFilter == null || entry.mealSlot == selectedSlotFilter }
            .filter { entry ->
                normalizedQuery.isEmpty() ||
                    entry.name.normalizeForSearch().contains(normalizedQuery) ||
                    entry.note.normalizeForSearch().contains(normalizedQuery) ||
                    entry.ingredients.any { it.name.normalizeForSearch().contains(normalizedQuery) }
            }
            .sortedWith(compareByDescending<FoodLogEntry> { it.dateIso }.thenByDescending { it.time })
            .groupBy { entry ->
                PastFoodGroupKey(
                    normalizedName = entry.name.trim().normalizeForSearch(),
                    calories = entry.totalCalories,
                    proteinInt = entry.totalProtein.toInt(),
                    carbsInt = entry.totalCarbs.toInt(),
                    fatInt = entry.totalFat.toInt()
                )
            }
            .values
            .map { group -> PastFoodSearchItem(latestEntry = group.first(), occurrences = group.size) }
            .toList()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Search Past Foods",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap a meal to choose date/slot, or + to add to $targetLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Search meals, notes, or ingredients...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                }
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSlotFilter == null,
                        onClick = { selectedSlotFilter = null },
                        label = { Text("All") }
                    )
                }
                items(MealSlot.entries.toTypedArray()) { slot ->
                    FilterChip(
                        selected = selectedSlotFilter == slot,
                        onClick = { selectedSlotFilter = if (selectedSlotFilter == slot) null else slot },
                        label = { Text(slot.displayName) }
                    )
                }
            }

            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (allFoodLogs.isEmpty()) {
                            "No logged meals yet."
                        } else {
                            "No past foods match \"${searchQuery.trim()}\""
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(filteredItems, key = { it.latestEntry.id }) { item ->
                        val entry = item.latestEntry
                        Card(
                            onClick = { onChooseDateAndDuplicate(entry) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.cadenceColors.surfaceContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = entry.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (entry.ingredients.isNotEmpty()) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "${entry.ingredients.size} ingr",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "${entry.totalCalories} kcal • ${entry.totalProtein.toInt()}g P • ${entry.totalCarbs.toInt()}g C • ${entry.totalFat.toInt()}g F",
                                        style = MaterialTheme.typography.bodySmall.merge(MonoNumberStyle),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    val countSuffix = if (item.occurrences > 1) " • ${item.occurrences}×" else ""
                                    Text(
                                        text = "Last: ${formatWeightDate(entry.dateIso)} • ${entry.mealSlot.displayName}$countSuffix",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                    )

                                    if (entry.note.isNotBlank()) {
                                        Text(
                                            text = entry.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                IconButton(onClick = { onQuickDuplicate(entry) }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add ${entry.name} to $targetLabel",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// INGREDIENTS EDITOR SECTION (SHARED BY QUICK ADD & STAPLE EDITOR)
// -------------------------------------------------------------------------
@Composable
private fun IngredientsEditorSection(
    ingredients: List<MealIngredient>,
    onAddIngredient: () -> Unit,
    onEditIngredient: (index: Int, ingredient: MealIngredient) -> Unit,
    onDeleteIngredient: (index: Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Recipe Ingredients (${ingredients.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            onClick = onAddIngredient,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add", style = MaterialTheme.typography.labelMedium)
        }
    }

    if (ingredients.isNotEmpty()) {
        val totalCals = ingredients.sumOf { it.calories }
        val totalProt = ingredients.sumOf { it.proteinGrams.toDouble() }.toInt()
        val totalCarbs = ingredients.sumOf { it.carbsGrams.toDouble() }.toInt()
        val totalFat = ingredients.sumOf { it.fatGrams.toDouble() }.toInt()

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Calculated Recipe Totals",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "$totalCals kcal • ${totalProt}g P • ${totalCarbs}g C • ${totalFat}g F",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ingredients.forEachIndexed { index, ing ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ing.name + if (ing.amountDescription.isNotBlank()) " (${ing.amountDescription})" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            val detail = buildString {
                                append("${ing.calories} kcal")
                                if (ing.proteinGrams > 0f) append(" • ${ing.proteinGrams.toInt()}g P")
                                if (ing.carbsGrams > 0f) append(" • ${ing.carbsGrams.toInt()}g C")
                                if (ing.fatGrams > 0f) append(" • ${ing.fatGrams.toInt()}g F")
                            }
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = { onEditIngredient(index, ing) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit ingredient",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onDeleteIngredient(index) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove ingredient",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseCaloriesInput(text: String): Int {
    val clean = text.trim().replace(',', '.')
    return clean.toIntOrNull()
        ?: clean.toDoubleOrNull()?.let { kotlin.math.round(it).toInt() }
        ?: 0
}

private fun parseMacroInput(text: String): Float {
    val clean = text.trim().replace(',', '.')
    return clean.toFloatOrNull() ?: 0f
}

private fun formatMacroInput(value: Float?): String {
    if (value == null || value <= 0f) return ""
    return if (value % 1f == 0f) value.toInt().toString() else value.toString()
}

// -------------------------------------------------------------------------
// INGREDIENT EDITOR DIALOG
// -------------------------------------------------------------------------
@Composable
private fun IngredientEditorDialog(
    initialIngredient: MealIngredient? = null,
    onDismiss: () -> Unit,
    onSave: (MealIngredient) -> Unit
) {
    var name by remember { mutableStateOf(initialIngredient?.name ?: "") }
    var amount by remember { mutableStateOf(initialIngredient?.amountDescription ?: "") }
    var calories by remember { mutableStateOf(initialIngredient?.calories?.takeIf { it > 0 }?.toString() ?: "") }
    var protein by remember { mutableStateOf(formatMacroInput(initialIngredient?.proteinGrams)) }
    var carbs by remember { mutableStateOf(formatMacroInput(initialIngredient?.carbsGrams)) }
    var fat by remember { mutableStateOf(formatMacroInput(initialIngredient?.fatGrams)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialIngredient == null) "Add Ingredient" else "Edit Ingredient") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ingredient Name") },
                    placeholder = { Text("e.g. Rolled Oats, Whey Protein") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount / Quantity") },
                    placeholder = { Text("e.g. 50g, 1 scoop (30g), 200ml") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Calories") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val ingredient = (initialIngredient ?: MealIngredient(name = "", calories = 0)).copy(
                            name = name.trim(),
                            amountDescription = amount.trim(),
                            calories = parseCaloriesInput(calories),
                            proteinGrams = parseMacroInput(protein),
                            carbsGrams = parseMacroInput(carbs),
                            fatGrams = parseMacroInput(fat)
                        )
                        onSave(ingredient)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// -------------------------------------------------------------------------
// QUICK ADD / EDIT FOOD DIALOG
// -------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickAddFoodDialog(
    initialEntry: FoodLogEntry?,
    initialMealSlot: MealSlot,
    onDismiss: () -> Unit,
    onSave: (name: String, calories: Int, prot: Float, carbs: Float, fat: Float, slot: MealSlot, note: String, saveAsStaple: Boolean, ingredients: List<MealIngredient>) -> Unit
) {
    var name by remember(initialEntry) { mutableStateOf(initialEntry?.name ?: "") }
    var calories by remember(initialEntry) { mutableStateOf(initialEntry?.calories?.toString() ?: "") }
    var protein by remember(initialEntry) { mutableStateOf(formatMacroInput(initialEntry?.proteinGrams)) }
    var carbs by remember(initialEntry) { mutableStateOf(formatMacroInput(initialEntry?.carbsGrams)) }
    var fat by remember(initialEntry) { mutableStateOf(formatMacroInput(initialEntry?.fatGrams)) }
    var selectedSlot by remember(initialEntry, initialMealSlot) { mutableStateOf(initialEntry?.mealSlot ?: initialMealSlot) }
    var note by remember(initialEntry) { mutableStateOf(initialEntry?.note ?: "") }
    var saveAsStaple by remember { mutableStateOf(false) }

    var ingredients by remember(initialEntry) { mutableStateOf(initialEntry?.ingredients ?: emptyList()) }
    var showIngredientDialog by remember { mutableStateOf(false) }
    var editingIngredientIndex by remember { mutableStateOf<Int?>(null) }
    var ingredientToEdit by remember { mutableStateOf<MealIngredient?>(null) }

    val hasIngredients = ingredients.isNotEmpty()
    val calcCals = if (hasIngredients) ingredients.sumOf { it.calories } else parseCaloriesInput(calories)
    val calcProt = if (hasIngredients) ingredients.sumOf { it.proteinGrams.toDouble() }.toFloat() else parseMacroInput(protein)
    val calcCarbs = if (hasIngredients) ingredients.sumOf { it.carbsGrams.toDouble() }.toFloat() else parseMacroInput(carbs)
    val calcFat = if (hasIngredients) ingredients.sumOf { it.fatGrams.toDouble() }.toFloat() else parseMacroInput(fat)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialEntry == null) "Log Food" else "Edit Food Entry") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meal / Food Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Meal Slot Selector Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialEntry == null) "Meal Box" else "Meal Box (Move Slot)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (initialEntry != null && selectedSlot != initialEntry.mealSlot) {
                        Text(
                            text = "Moving to ${selectedSlot.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.displayName) }
                        )
                    }
                }

                // Ingredients Section
                IngredientsEditorSection(
                    ingredients = ingredients,
                    onAddIngredient = {
                        editingIngredientIndex = null
                        ingredientToEdit = null
                        showIngredientDialog = true
                    },
                    onEditIngredient = { idx, ing ->
                        editingIngredientIndex = idx
                        ingredientToEdit = ing
                        showIngredientDialog = true
                    },
                    onDeleteIngredient = { idx ->
                        ingredients = ingredients.toMutableList().also { it.removeAt(idx) }
                    }
                )

                // Manual macro inputs only if no ingredients are specified
                if (!hasIngredients) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = calories,
                            onValueChange = { calories = it },
                            label = { Text("Calories") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = protein,
                            onValueChange = { protein = it },
                            label = { Text("Protein (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = carbs,
                            onValueChange = { carbs = it },
                            label = { Text("Carbs (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = fat,
                            onValueChange = { fat = it },
                            label = { Text("Fat (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Serving description or note") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (initialEntry == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { saveAsStaple = !saveAsStaple }
                    ) {
                        Checkbox(
                            checked = saveAsStaple,
                            onCheckedChange = { saveAsStaple = it }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save as Pinned Staple", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name.trim(),
                            calcCals,
                            calcProt,
                            calcCarbs,
                            calcFat,
                            selectedSlot,
                            note.trim(),
                            saveAsStaple,
                            ingredients
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showIngredientDialog) {
        IngredientEditorDialog(
            initialIngredient = ingredientToEdit,
            onDismiss = { showIngredientDialog = false },
            onSave = { saved ->
                val list = ingredients.toMutableList()
                val idx = editingIngredientIndex
                if (idx != null && idx in list.indices) {
                    list[idx] = saved
                } else {
                    list.add(saved)
                }
                ingredients = list
                showIngredientDialog = false
            }
        )
    }
}

// -------------------------------------------------------------------------
// STAPLE EDITOR DIALOG
// -------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StapleEditorDialog(
    initialStaple: SavedMeal?,
    onDismiss: () -> Unit,
    onSave: (SavedMeal) -> Unit
) {
    var name by remember { mutableStateOf(initialStaple?.name ?: "") }
    var calories by remember { mutableStateOf(initialStaple?.calories?.takeIf { it > 0 }?.toString() ?: "") }
    var protein by remember { mutableStateOf(formatMacroInput(initialStaple?.proteinGrams)) }
    var carbs by remember { mutableStateOf(formatMacroInput(initialStaple?.carbsGrams)) }
    var fat by remember { mutableStateOf(formatMacroInput(initialStaple?.fatGrams)) }
    var servingDesc by remember { mutableStateOf(initialStaple?.servingDescription ?: "") }
    var selectedSlot by remember { mutableStateOf(initialStaple?.defaultMealSlot ?: MealSlot.BREAKFAST) }
    var isPinned by remember { mutableStateOf(initialStaple?.isPinnedStaple ?: true) }

    var ingredients by remember { mutableStateOf(initialStaple?.ingredients ?: emptyList()) }
    var showIngredientDialog by remember { mutableStateOf(false) }
    var editingIngredientIndex by remember { mutableStateOf<Int?>(null) }
    var ingredientToEdit by remember { mutableStateOf<MealIngredient?>(null) }

    val hasIngredients = ingredients.isNotEmpty()
    val calcCals = if (hasIngredients) ingredients.sumOf { it.calories } else parseCaloriesInput(calories)
    val calcProt = if (hasIngredients) ingredients.sumOf { it.proteinGrams.toDouble() }.toFloat() else parseMacroInput(protein)
    val calcCarbs = if (hasIngredients) ingredients.sumOf { it.carbsGrams.toDouble() }.toFloat() else parseMacroInput(carbs)
    val calcFat = if (hasIngredients) ingredients.sumOf { it.fatGrams.toDouble() }.toFloat() else parseMacroInput(fat)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialStaple == null) "New Staple Meal" else "Edit Staple") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Staple Name") },
                    placeholder = { Text("e.g. Overnight Oats, Protein Alfajor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = servingDesc,
                    onValueChange = { servingDesc = it },
                    label = { Text("Serving description (e.g. 1 jar, 1 unit)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Ingredients Section
                IngredientsEditorSection(
                    ingredients = ingredients,
                    onAddIngredient = {
                        editingIngredientIndex = null
                        ingredientToEdit = null
                        showIngredientDialog = true
                    },
                    onEditIngredient = { idx, ing ->
                        editingIngredientIndex = idx
                        ingredientToEdit = ing
                        showIngredientDialog = true
                    },
                    onDeleteIngredient = { idx ->
                        ingredients = ingredients.toMutableList().also { it.removeAt(idx) }
                    }
                )

                // Manual macro inputs only if no ingredients are specified
                if (!hasIngredients) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = calories,
                            onValueChange = { calories = it },
                            label = { Text("Calories") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = protein,
                            onValueChange = { protein = it },
                            label = { Text("Protein (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = carbs,
                            onValueChange = { carbs = it },
                            label = { Text("Carbs (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = fat,
                            onValueChange = { fat = it },
                            label = { Text("Fat (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                Text("Default Meal Slot", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val meal = (initialStaple ?: SavedMeal(
                            id = UUID.randomUUID().toString(),
                            name = "",
                            calories = 0
                        )).copy(
                            name = name.trim(),
                            calories = calcCals,
                            proteinGrams = calcProt,
                            carbsGrams = calcCarbs,
                            fatGrams = calcFat,
                            servingDescription = servingDesc.trim(),
                            defaultMealSlot = selectedSlot,
                            isPinnedStaple = isPinned,
                            ingredients = ingredients
                        )
                        onSave(meal)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showIngredientDialog) {
        IngredientEditorDialog(
            initialIngredient = ingredientToEdit,
            onDismiss = { showIngredientDialog = false },
            onSave = { saved ->
                val list = ingredients.toMutableList()
                val idx = editingIngredientIndex
                if (idx != null && idx in list.indices) {
                    list[idx] = saved
                } else {
                    list.add(saved)
                }
                ingredients = list
                showIngredientDialog = false
            }
        )
    }
}

// -------------------------------------------------------------------------
// ANALYSIS MODE SELECTOR (FAST VS DEEP ANALYSIS)
// -------------------------------------------------------------------------
@Composable
private fun AnalysisModeSelector(
    deepAnalysis: Boolean,
    onSelect: (Boolean) -> Unit,
    deepSubtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = !deepAnalysis,
            onClick = { onSelect(false) },
            leadingIcon = if (!deepAnalysis) {
                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
            label = { Text("Fast", style = MaterialTheme.typography.labelMedium) }
        )
        FilterChip(
            selected = deepAnalysis,
            onClick = { onSelect(true) },
            leadingIcon = if (deepAnalysis) {
                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
            label = { Text("Deep Analysis", style = MaterialTheme.typography.labelMedium) }
        )
        Text(
            text = if (deepAnalysis) deepSubtitle else "Quick estimate",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// -------------------------------------------------------------------------
// SCAN RESULT REVIEW DIALOG
// -------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScanResultReviewDialog(
    result: FoodScanResult,
    isDeepAnalysis: Boolean,
    isRefining: Boolean,
    followUpHistory: List<Pair<String, String>>,
    canEscalateOrRefine: Boolean,
    onEscalateToDeep: () -> Unit,
    onSendFollowUp: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (name: String, calories: Int, prot: Float, carbs: Float, fat: Float, slot: MealSlot, note: String, portionMultiplier: Float, saveAsStaple: Boolean) -> Unit
) {
    var multiplier by remember { mutableFloatStateOf(1.0f) }
    var name by remember(result) { mutableStateOf(result.mealName) }
    var servingDesc by remember(result) { mutableStateOf(result.servingDescription) }
    var baseCalories by remember(result) { mutableIntStateOf(result.calories) }
    var baseProtein by remember(result) { mutableFloatStateOf(result.proteinGrams) }
    var baseCarbs by remember(result) { mutableFloatStateOf(result.carbsGrams) }
    var baseFat by remember(result) { mutableFloatStateOf(result.fatGrams) }
    var selectedSlot by remember { mutableStateOf(MealSlot.LUNCH) }
    var saveAsStaple by remember { mutableStateOf(false) }
    var followUpInput by remember { mutableStateOf("") }

    val currentCals = (baseCalories * multiplier).toInt()
    val currentProt = baseProtein * multiplier
    val currentCarbs = baseCarbs * multiplier
    val currentFat = baseFat * multiplier

    AlertDialog(
        onDismissRequest = { if (!isRefining) onDismiss() },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gemini AI Estimate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isDeepAnalysis) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.cadenceColors.surfaceContainerHigh
                ) {
                    Text(
                        text = if (isDeepAnalysis) "Deep" else "Fast",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDeepAnalysis) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meal Name") },
                    placeholder = { Text("e.g. Silpancho, Oatmeal bowl") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = servingDesc,
                    onValueChange = { servingDesc = it },
                    label = { Text("Serving Description / Portion") },
                    placeholder = { Text("e.g. 1 plate (~400g), 1 jar, 2 units") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Multiplier Chips
                Text("Portion Multiplier", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { m ->
                        FilterChip(
                            selected = multiplier == m,
                            onClick = { multiplier = m },
                            label = { Text("${m}x") }
                        )
                    }
                }

                // Detected breakdown card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$currentCals kcal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${currentProt.toInt()}g Protein  •  ${currentCarbs.toInt()}g Carbs  •  ${currentFat.toInt()}g Fat",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (result.notes.isNotBlank()) {
                    Text(
                        text = "Note: ${result.notes}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                }

                if (!isDeepAnalysis && canEscalateOrRefine) {
                    OutlinedButton(
                        onClick = onEscalateToDeep,
                        enabled = !isRefining,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Re-run with Deep Analysis")
                    }
                }

                // One-time AI Breakdown (not saved to log)
                if (result.detailedReasoning.isNotBlank() || followUpHistory.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.cadenceColors.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "AI Breakdown (review only — not saved)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (result.detailedReasoning.isNotBlank()) {
                                SelectionContainer {
                                    Text(
                                        text = result.detailedReasoning,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            if (followUpHistory.isNotEmpty()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Text(
                                    text = "Conversation History",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                followUpHistory.forEach { (userQ, _) ->
                                    Text(
                                        text = "You: $userQ",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Multi-turn follow-up box
                if (canEscalateOrRefine) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = followUpInput,
                            onValueChange = { followUpInput = it },
                            enabled = !isRefining,
                            label = { Text("Refine with AI") },
                            placeholder = { Text("e.g. no rice underneath, half portion...") },
                            modifier = Modifier.weight(1f),
                            maxLines = 3
                        )
                        IconButton(
                            onClick = {
                                val msg = followUpInput.trim()
                                if (msg.isNotEmpty()) {
                                    followUpInput = ""
                                    onSendFollowUp(msg)
                                }
                            },
                            enabled = !isRefining && followUpInput.isNotBlank()
                        ) {
                            if (isRefining) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send follow-up",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Text("Meal Slot", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.displayName) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { saveAsStaple = !saveAsStaple }
                ) {
                    Checkbox(
                        checked = saveAsStaple,
                        onCheckedChange = { saveAsStaple = it }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save to Staples", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isRefining,
                onClick = {
                    onConfirm(
                        name.trim().ifBlank { "Estimated Meal" },
                        currentCals,
                        currentProt,
                        currentCarbs,
                        currentFat,
                        selectedSlot,
                        servingDesc.trim(),
                        multiplier,
                        saveAsStaple
                    )
                }
            ) {
                Text("Confirm & Log")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isRefining,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}
