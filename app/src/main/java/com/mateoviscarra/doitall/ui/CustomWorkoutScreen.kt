package com.mateoviscarra.doitall.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mateoviscarra.doitall.calendar.CalendarManager
import com.mateoviscarra.doitall.data.Category
import com.mateoviscarra.doitall.data.CategoryExercise
import com.mateoviscarra.doitall.data.CompletedExerciseRecord
import com.mateoviscarra.doitall.data.WorkoutSessionRecord
import com.mateoviscarra.doitall.data.formatExerciseWeight
import com.mateoviscarra.doitall.data.persist.ExerciseLogState
import com.mateoviscarra.doitall.data.persist.WeightUnit
import com.mateoviscarra.doitall.data.persist.WorkoutStateStore
import com.mateoviscarra.doitall.ui.theme.MonoNumberStyle
import com.mateoviscarra.doitall.ui.theme.cadenceColors
import com.mateoviscarra.doitall.viewmodel.CustomExercise
import com.mateoviscarra.doitall.viewmodel.CustomWorkoutViewModel
import com.mateoviscarra.doitall.viewmodel.HistoryViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomWorkoutScreen(
    calendarManager: CalendarManager,
    categories: List<Category> = emptyList(),
    store: WorkoutStateStore? = null,
    onBack: () -> Unit,
    viewModel: CustomWorkoutViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    historyViewModel: HistoryViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val workoutTitle by viewModel.workoutTitle.collectAsStateWithLifecycle()

    var savedExerciseLogs by remember { mutableStateOf<Map<String, ExerciseLogState>>(emptyMap()) }
    LaunchedEffect(store) {
        if (store != null) {
            savedExerciseLogs = runCatching { store.loadPersistRoot().logs }.getOrDefault(emptyMap())
        }
    }

    var isLoading by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingExerciseIndex by remember { mutableStateOf<Int?>(null) }
    var showTitleDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showTitleDialog = true }
                    ) {
                        Text(
                            text = workoutTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Rename workout",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (exercises.isNotEmpty()) {
                        IconButton(
                            onClick = { showFinishDialog = true },
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = "Finish Workout",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear All"
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (exercises.isNotEmpty()) {
                item {
                    val doneCount = exercises.count { it.isDone }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$doneCount/${exercises.size} exercises completed • Saved locally",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { showClearDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Clear", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            if (exercises.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No exercises yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Pick from your exercise library or add one-off exercises without changing your split.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            itemsIndexed(exercises) { index, exercise ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingExerciseIndex = index },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (exercise.isDone) {
                            MaterialTheme.cadenceColors.surfaceContainerLow
                        } else {
                            MaterialTheme.cadenceColors.surfaceContainer
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(onClick = {
                                viewModel.toggleDone(index)
                            }) {
                                Icon(
                                    imageVector = if (exercise.isDone) {
                                        Icons.Filled.CheckCircle
                                    } else {
                                        Icons.Outlined.CheckCircle
                                    },
                                    contentDescription = if (exercise.isDone) "Mark as not done" else "Mark as done",
                                    tint = if (exercise.isDone) {
                                        MaterialTheme.cadenceColors.success
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (exercise.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                    modifier = Modifier.alpha(if (exercise.isDone) 0.6f else 1f)
                                )
                                val repsLabel = if (exercise.usePerSetReps && exercise.repsPerSet.isNotEmpty()) {
                                    exercise.repsPerSet.take(exercise.sets).joinToString(", ")
                                } else {
                                    "${exercise.reps} reps"
                                }
                                val displayWeight = if (exercise.usePerSetWeights && exercise.weightsPerSet.isNotEmpty()) {
                                    exercise.weightsPerSet.take(exercise.sets).joinToString(", ")
                                } else {
                                    exercise.weight
                                }
                                val weightStr = formatExerciseWeight(
                                    weight = displayWeight,
                                    isBodyweight = exercise.isBodyweight,
                                    unitLabel = exercise.weightUnit.name.lowercase()
                                )
                                Text(
                                    text = "${exercise.sets} sets × $repsLabel" +
                                        if (weightStr.isNotEmpty()) " @ $weightStr" else "",
                                    style = MaterialTheme.typography.bodyMedium.merge(MonoNumberStyle),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.alpha(if (exercise.isDone) 0.6f else 1f)
                                )
                            }
                        }
                        IconButton(onClick = {
                            viewModel.removeExercise(index)
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove exercise",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Add Exercise")
                }
            }

            if (exercises.isNotEmpty()) {
                item {
                    Button(
                        onClick = { showFinishDialog = true },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Finish Workout", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        CustomExerciseEditorDialog(
            initialExercise = null,
            categories = categories,
            savedExerciseLogs = savedExerciseLogs,
            onDismiss = { showAddDialog = false },
            onSave = { exercise ->
                viewModel.addExercise(exercise)
                showAddDialog = false
            }
        )
    }

    editingExerciseIndex?.let { idx ->
        val current = exercises.getOrNull(idx)
        if (current != null) {
            CustomExerciseEditorDialog(
                initialExercise = current,
                categories = categories,
                savedExerciseLogs = savedExerciseLogs,
                onDismiss = { editingExerciseIndex = null },
                onSave = { updated ->
                    viewModel.updateExercise(idx, updated)
                    editingExerciseIndex = null
                }
            )
        }
    }

    if (showTitleDialog) {
        var draftTitle by remember(workoutTitle) { mutableStateOf(workoutTitle) }
        AlertDialog(
            onDismissRequest = { showTitleDialog = false },
            title = { Text("Rename Custom Workout") },
            text = {
                OutlinedTextField(
                    value = draftTitle,
                    onValueChange = { draftTitle = it },
                    label = { Text("Workout title") },
                    placeholder = { Text("e.g. Legs (with friend)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateWorkoutTitle(draftTitle)
                        showTitleDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTitleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Custom Workout") },
            text = { Text("Are you sure you want to remove all exercises from this custom workout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAll()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showFinishDialog) {
        val completedExercises = remember(exercises) {
            val doneList = exercises.filter { it.isDone }
            val toRecord = if (doneList.isNotEmpty()) doneList else exercises
            toRecord.map { ex ->
                val effectiveWeight = if (ex.usePerSetWeights && ex.weightsPerSet.isNotEmpty()) {
                    ex.weightsPerSet.take(ex.sets).joinToString(", ") { it.trim() }
                } else {
                    ex.weight
                }
                val numWeight = Regex("""[+-]?[\d.]+""").findAll(effectiveWeight)
                    .mapNotNull { it.value.toDoubleOrNull() }
                    .maxOrNull() ?: 0.0
                val repsSummary = if (ex.usePerSetReps && ex.repsPerSet.isNotEmpty()) {
                    ex.repsPerSet.take(ex.sets).joinToString(", ")
                } else {
                    ex.reps.toString()
                }
                val resolvedId = ex.exerciseId.ifBlank {
                    ex.name.lowercase().trim().replace(Regex("""\s+"""), "_")
                }
                CompletedExerciseRecord(
                    exerciseId = resolvedId,
                    exerciseName = ex.name,
                    sets = ex.sets,
                    repsSummary = repsSummary,
                    weight = effectiveWeight,
                    numericWeight = numWeight,
                    weightUnit = ex.weightUnit,
                    isBodyweight = ex.isBodyweight,
                    usesStraps = false,
                    comment = ""
                )
            }
        }

        UnifiedFinishWorkoutDialog(
            workoutTitle = workoutTitle,
            completedExercises = completedExercises,
            isCalendarConnected = calendarManager.isConnected(),
            onDismiss = { showFinishDialog = false },
            onConfirm = { uncheckAfter, syncToCalendar, durationMinutes, timingOption, customDate, customStartTime ->
                showFinishDialog = false
                val sessionDate = if (timingOption == WorkoutTimingOption.CUSTOM) {
                    customDate.toString()
                } else {
                    LocalDate.now().toString()
                }
                val session = WorkoutSessionRecord(
                    id = UUID.randomUUID().toString(),
                    dayTitle = workoutTitle,
                    dateIso = sessionDate,
                    durationMinutes = durationMinutes,
                    exercises = completedExercises
                )
                historyViewModel.recordSession(session)
                if (uncheckAfter) {
                    viewModel.uncheckAll()
                }

                if (syncToCalendar) {
                    isLoading = true
                    scope.launch {
                        val (date, startHour, startMinute) = when (timingOption) {
                            WorkoutTimingOption.CUSTOM -> Triple(customDate, customStartTime.hour, customStartTime.minute)
                            WorkoutTimingOption.FINISHED_NOW -> {
                                val now = LocalTime.now()
                                val start = now.minusMinutes(durationMinutes.toLong())
                                Triple(LocalDate.now(), start.hour, start.minute)
                            }
                            WorkoutTimingOption.STARTED_NOW -> {
                                val now = LocalTime.now()
                                Triple(LocalDate.now(), now.hour, now.minute)
                            }
                        }

                        val description = buildString {
                            val listToLog = exercises.filter { it.isDone }.ifEmpty { exercises }
                            listToLog.forEachIndexed { index, exercise ->
                                append("${exercise.name}: ${exercise.sets} sets × ${exercise.reps} reps")
                                val weightStr = formatExerciseWeight(
                                    weight = exercise.weight,
                                    isBodyweight = exercise.isBodyweight,
                                    unitLabel = exercise.weightUnit.name.lowercase()
                                )
                                if (weightStr.isNotEmpty()) {
                                    append(" @ $weightStr")
                                }
                                if (index < listToLog.size - 1) append("\n")
                            }
                        }

                        val result = calendarManager.createWorkoutEvent(
                            title = workoutTitle,
                            date = date,
                            startHour = startHour,
                            startMinute = startMinute,
                            durationMinutes = durationMinutes,
                            description = description
                        )
                        result.fold(
                            onSuccess = {
                                snackbarHostState.showSnackbar("Workout saved to History and added to Google Calendar!")
                            },
                            onFailure = {
                                snackbarHostState.showSnackbar("Workout saved to History, but Google Calendar sync failed: ${it.message}")
                            }
                        )
                        isLoading = false
                    }
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("Workout saved to History!")
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomExerciseEditorDialog(
    initialExercise: CustomExercise?,
    categories: List<Category>,
    savedExerciseLogs: Map<String, ExerciseLogState>,
    onDismiss: () -> Unit,
    onSave: (CustomExercise) -> Unit
) {
    val isEdit = initialExercise != null
    val hasCatalog = categories.any { it.exercises.isNotEmpty() }
    var useCatalog by remember { mutableStateOf(!isEdit && hasCatalog) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("all") }
    var selectedExerciseId by remember { mutableStateOf(initialExercise?.exerciseId.orEmpty()) }

    var name by remember { mutableStateOf(initialExercise?.name.orEmpty()) }
    var sets by remember { mutableIntStateOf(initialExercise?.sets ?: 3) }
    var usePerSetReps by remember { mutableStateOf(initialExercise?.usePerSetReps ?: false) }
    var reps by remember { mutableIntStateOf(initialExercise?.reps ?: 10) }
    var repsPerSet by remember {
        mutableStateOf(
            initialExercise?.repsPerSet?.takeIf { it.isNotEmpty() }
                ?: List(initialExercise?.sets ?: 3) { initialExercise?.reps ?: 10 }
        )
    }
    var usePerSetWeights by remember { mutableStateOf(initialExercise?.usePerSetWeights ?: false) }
    var weight by remember { mutableStateOf(initialExercise?.weight.orEmpty()) }
    var weightsPerSet by remember {
        mutableStateOf(
            initialExercise?.weightsPerSet?.takeIf { it.isNotEmpty() }
                ?: List(initialExercise?.sets ?: 3) { initialExercise?.weight.orEmpty() }
        )
    }
    var isBodyweight by remember { mutableStateOf(initialExercise?.isBodyweight ?: false) }
    var weightUnit by remember { mutableStateOf(initialExercise?.weightUnit ?: WeightUnit.KG) }

    fun applyCatalogExercise(ex: CategoryExercise) {
        selectedExerciseId = ex.id
        name = ex.name
        val saved = savedExerciseLogs[ex.id]
        sets = (saved?.sets ?: ex.defaultSets).coerceIn(1, 10)
        val savedReps = saved?.repsSingle ?: saved?.repsPerSet?.firstOrNull()
        reps = savedReps?.coerceIn(1, 30)
            ?: Regex("""\d+""").find(ex.defaultReps)?.value?.toIntOrNull()?.coerceIn(1, 30)
            ?: 10
        usePerSetReps = saved?.usePerSetReps ?: false
        repsPerSet = saved?.repsPerSet?.takeIf { it.isNotEmpty() } ?: List(sets) { reps }
        isBodyweight = ex.isBodyweight
        weightUnit = saved?.weightUnit ?: if (ex.weightUnit.equals("lbs", ignoreCase = true)) {
            WeightUnit.LBS
        } else {
            WeightUnit.KG
        }
        val rawWeight = saved?.weight ?: ex.defaultLoad
        weight = Regex("""[+-]?[\d.]+""").find(rawWeight)?.value
            ?: if (rawWeight.equals("BW", ignoreCase = true)) "" else rawWeight
        usePerSetWeights = saved?.usePerSetWeights ?: false
        weightsPerSet = saved?.weightsPerSet?.takeIf { it.isNotEmpty() } ?: List(sets) { weight }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Edit Exercise" else "Add Exercise") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isEdit && hasCatalog) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = useCatalog,
                            onClick = { useCatalog = true },
                            label = { Text("From Exercise List") }
                        )
                        FilterChip(
                            selected = !useCatalog,
                            onClick = {
                                useCatalog = false
                                selectedExerciseId = ""
                            },
                            label = { Text("Custom") }
                        )
                    }
                }

                if (!isEdit && useCatalog && hasCatalog) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search exercises") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategoryId == "all",
                                onClick = { selectedCategoryId = "all" },
                                label = { Text("All") }
                            )
                        }
                        items(categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = cat.id },
                                label = { Text(cat.name) }
                            )
                        }
                    }

                    val matching = remember(categories, selectedCategoryId, searchQuery) {
                        val base = if (selectedCategoryId == "all") {
                            categories.flatMap { it.exercises }.distinctBy { it.id }
                        } else {
                            categories.firstOrNull { it.id == selectedCategoryId }?.exercises.orEmpty()
                        }
                        val q = searchQuery.trim().lowercase()
                        if (q.isBlank()) base else base.filter { it.name.lowercase().contains(q) }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 170.dp)
                    ) {
                        if (matching.isEmpty()) {
                            Text(
                                text = "No matching exercises. Switch to \"Custom\" to add a one-off.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                items(matching, key = { it.id }) { ex ->
                                    val isSelected = selectedExerciseId == ex.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { applyCatalogExercise(ex) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = ex.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Exercise name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                if (name.isNotBlank() || !useCatalog || isEdit) {
                    if (!isEdit && useCatalog && name.isNotBlank()) {
                        Text(
                            text = "Selected: $name",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = "Sets: $sets",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = sets.toFloat(),
                        onValueChange = { raw ->
                            val nextSets = raw.toInt()
                            sets = nextSets
                            if (repsPerSet.size != nextSets) {
                                repsPerSet = List(nextSets) { i ->
                                    repsPerSet.getOrElse(i) { repsPerSet.lastOrNull() ?: reps }
                                }
                            }
                            if (weightsPerSet.size != nextSets) {
                                weightsPerSet = List(nextSets) { i ->
                                    weightsPerSet.getOrElse(i) { weightsPerSet.lastOrNull() ?: weight }
                                }
                            }
                        },
                        valueRange = 1f..10f,
                        steps = 8,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val togglePerSetReps: (Boolean) -> Unit = { checked ->
                        usePerSetReps = checked
                        if (checked) {
                            if (repsPerSet.size != sets) {
                                repsPerSet = List(sets) { reps }
                            }
                        } else {
                            reps = (repsPerSet.firstOrNull() ?: reps).coerceIn(1, 30)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (usePerSetReps) "Reps (per set)" else "Reps: $reps",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { togglePerSetReps(!usePerSetReps) }
                        ) {
                            Checkbox(
                                checked = usePerSetReps,
                                onCheckedChange = togglePerSetReps
                            )
                            Text("Per set", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    if (usePerSetReps) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (i in 0 until sets) {
                                val repVal = repsPerSet.getOrElse(i) { reps }
                                var tempRepText by remember(i, repVal) { mutableStateOf(repVal.toString()) }
                                OutlinedTextField(
                                    value = tempRepText,
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.take(3)
                                        tempRepText = digits
                                        val num = digits.toIntOrNull() ?: 0
                                        val list = repsPerSet.toMutableList()
                                        while (list.size <= i) list.add(reps)
                                        list[i] = num
                                        repsPerSet = list
                                    },
                                    label = { Text("S${i + 1}") },
                                    modifier = Modifier.width(68.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )
                            }
                        }
                    } else {
                        Slider(
                            value = reps.toFloat(),
                            onValueChange = { reps = it.toInt() },
                            valueRange = 1f..30f,
                            steps = 28,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isBodyweight,
                            onCheckedChange = { isBodyweight = it }
                        )
                        Text("Bodyweight exercise")
                    }

                    val togglePerSetWeights: (Boolean) -> Unit = { checked ->
                        usePerSetWeights = checked
                        if (checked) {
                            if (weightsPerSet.size != sets || weightsPerSet.all { it.isBlank() }) {
                                weightsPerSet = List(sets) { weight.trim() }
                            }
                        } else {
                            weightsPerSet.firstOrNull()?.let { firstW ->
                                weight = firstW
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBodyweight) "Added weight" else "Weight",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { togglePerSetWeights(!usePerSetWeights) }
                        ) {
                            Checkbox(
                                checked = usePerSetWeights,
                                onCheckedChange = togglePerSetWeights
                            )
                            Text("Per set", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    if (usePerSetWeights) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (i in 0 until sets) {
                                val wVal = weightsPerSet.getOrElse(i) { weight }
                                var tempWText by remember(i, wVal) { mutableStateOf(wVal) }
                                OutlinedTextField(
                                    value = tempWText,
                                    onValueChange = { raw ->
                                        tempWText = raw
                                        val list = weightsPerSet.toMutableList()
                                        while (list.size <= i) list.add("")
                                        list[i] = raw
                                        weightsPerSet = list
                                    },
                                    label = { Text("S${i + 1}") },
                                    modifier = Modifier.width(76.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                            }
                        }
                    } else {
                        val weightInteractionSource = remember { MutableInteractionSource() }
                        LaunchedEffect(weightInteractionSource) {
                            weightInteractionSource.interactions.collect {
                                if (it is FocusInteraction.Focus && weight.isNotEmpty()) {
                                    weight = ""
                                }
                            }
                        }
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = {
                                Text(if (isBodyweight) "Added weight (optional)" else "Weight")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            interactionSource = weightInteractionSource,
                            singleLine = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = weightUnit == WeightUnit.KG,
                            onClick = { weightUnit = WeightUnit.KG },
                            label = { Text("kg") }
                        )
                        FilterChip(
                            selected = weightUnit == WeightUnit.LBS,
                            onClick = { weightUnit = WeightUnit.LBS },
                            label = { Text("lbs") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val finalWeightsPerSet = if (usePerSetWeights) {
                            weightsPerSet.take(sets).map { it.trim() }
                        } else emptyList()
                        val finalWeight = if (usePerSetWeights && finalWeightsPerSet.isNotEmpty()) {
                            finalWeightsPerSet.joinToString(", ")
                        } else {
                            weight.trim()
                        }
                        val finalRepsPerSet = if (usePerSetReps) repsPerSet.take(sets) else emptyList()
                        val finalReps = if (usePerSetReps) {
                            finalRepsPerSet.firstOrNull() ?: reps
                        } else reps
                        onSave(
                            CustomExercise(
                                name = name.trim(),
                                sets = sets,
                                reps = finalReps,
                                weight = finalWeight,
                                isBodyweight = isBodyweight,
                                weightUnit = weightUnit,
                                isDone = initialExercise?.isDone ?: false,
                                exerciseId = selectedExerciseId,
                                usePerSetReps = usePerSetReps,
                                repsPerSet = finalRepsPerSet,
                                usePerSetWeights = usePerSetWeights,
                                weightsPerSet = finalWeightsPerSet
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text(if (isEdit) "Save" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
