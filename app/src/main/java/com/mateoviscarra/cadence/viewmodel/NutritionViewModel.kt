package com.mateoviscarra.cadence.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mateoviscarra.cadence.data.DayNutritionTotals
import com.mateoviscarra.cadence.data.EntrySource
import com.mateoviscarra.cadence.data.FoodLogEntry
import com.mateoviscarra.cadence.data.HandScaleReference
import com.mateoviscarra.cadence.data.MealSlot
import com.mateoviscarra.cadence.data.NutritionGoals
import com.mateoviscarra.cadence.data.NutritionRepository
import com.mateoviscarra.cadence.data.PillLogEntry
import com.mateoviscarra.cadence.data.SavedMeal
import com.mateoviscarra.cadence.data.SupplementPill
import com.mateoviscarra.cadence.data.WeightLogEntry
import com.mateoviscarra.cadence.data.persist.WeightUnit
import com.mateoviscarra.cadence.network.AiAnalysisCoordinator
import com.mateoviscarra.cadence.network.AiScanUiState
import com.mateoviscarra.cadence.network.MenuCoachUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class NutritionViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: NutritionRepository = NutritionRepository(application)
) : AndroidViewModel(application) {

    private val _selectedDate = MutableStateFlow(LocalDate.now().toString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    val goals: StateFlow<NutritionGoals> = repository.goals
    val userProfile: StateFlow<com.mateoviscarra.cadence.data.UserProfile> = repository.userProfile
    val savedMeals: StateFlow<List<SavedMeal>> = repository.savedMeals
    val allFoodLogs: StateFlow<List<FoodLogEntry>> = repository.foodLogs
    val allWeightLogs: StateFlow<List<WeightLogEntry>> = repository.weightLogs
    val supplements: StateFlow<List<SupplementPill>> = repository.supplements
    val allPillLogs: StateFlow<List<PillLogEntry>> = repository.pillLogs
    val aiPrompt: StateFlow<String> = repository.aiPrompt
    val handScaleRef: StateFlow<HandScaleReference> = repository.handScaleRef
    val geminiApiKey: StateFlow<String> = repository.geminiApiKey

    // Weight for currently selected date
    val currentDayWeight: StateFlow<WeightLogEntry?> = combine(
        allWeightLogs,
        selectedDate
    ) { logs, dateIso ->
        logs.firstOrNull { it.dateIso == dateIso }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Latest weight overall
    val latestWeight: StateFlow<WeightLogEntry?> = allWeightLogs.map { logs ->
        logs.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 7-day moving average weight
    val sevenDayAverageWeight: StateFlow<Float?> = allWeightLogs.map { logs ->
        if (logs.isEmpty()) null
        else {
            val recent = logs.take(7)
            recent.map { it.weight }.average().toFloat()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Weekly delta: difference between latest 7-day average and previous 7 days (or previous logged weight)
    val weeklyWeightDelta: StateFlow<Float?> = allWeightLogs.map { logs ->
        if (logs.size < 2) null
        else {
            val first7 = logs.take(7)
            val next7 = logs.drop(7).take(7)
            if (next7.isNotEmpty()) {
                val avg1 = first7.map { it.weight }.average().toFloat()
                val avg2 = next7.map { it.weight }.average().toFloat()
                avg1 - avg2
            } else {
                // If fewer than 14 entries, compare latest vs oldest available
                logs.first().weight - logs.last().weight
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Filtered logs for currently selected date
    val currentDayLogs: StateFlow<List<FoodLogEntry>> = combine(
        allFoodLogs,
        selectedDate
    ) { logs, dateIso ->
        logs.filter { it.dateIso == dateIso }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentDayPillLogs: StateFlow<List<PillLogEntry>> = combine(
        allPillLogs,
        selectedDate
    ) { logs, dateIso ->
        logs.filter { it.dateIso == dateIso }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Daily totals for currently selected date (food + taken pills with calories/macros)
    val currentDayTotals: StateFlow<DayNutritionTotals> = combine(
        currentDayLogs,
        currentDayPillLogs,
        selectedDate
    ) { logs, pLogs, dateIso ->
        DayNutritionTotals(
            dateIso = dateIso,
            totalCalories = logs.sumOf { it.totalCalories } + pLogs.sumOf { it.calories },
            totalProtein = (logs.sumOf { it.totalProtein.toDouble() } + pLogs.sumOf { it.proteinGrams.toDouble() }).toFloat(),
            totalCarbs = (logs.sumOf { it.totalCarbs.toDouble() } + pLogs.sumOf { it.carbsGrams.toDouble() }).toFloat(),
            totalFat = (logs.sumOf { it.totalFat.toDouble() } + pLogs.sumOf { it.fatGrams.toDouble() }).toFloat(),
            entries = logs,
            pillLogs = pLogs
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DayNutritionTotals(LocalDate.now().toString(), 0, 0f, 0f, 0f, emptyList(), emptyList())
    )

    // --- Date Navigation ---
    fun selectDate(dateIso: String) {
        _selectedDate.value = dateIso
    }

    fun goToToday() {
        _selectedDate.value = LocalDate.now().toString()
    }

    fun previousDay() {
        val current = runCatching { LocalDate.parse(_selectedDate.value) }.getOrDefault(LocalDate.now())
        _selectedDate.value = current.minusDays(1).toString()
    }

    fun nextDay() {
        val current = runCatching { LocalDate.parse(_selectedDate.value) }.getOrDefault(LocalDate.now())
        _selectedDate.value = current.plusDays(1).toString()
    }

    // --- Food Logging ---
    fun logStaple(staple: SavedMeal, mealSlot: MealSlot = staple.defaultMealSlot) {
        val nowTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        val entry = FoodLogEntry(
            dateIso = _selectedDate.value,
            time = nowTime,
            mealSlot = mealSlot,
            name = staple.name,
            calories = staple.totalCalories,
            proteinGrams = staple.totalProtein,
            carbsGrams = staple.totalCarbs,
            fatGrams = staple.totalFat,
            portionMultiplier = 1.0f,
            source = EntrySource.STAPLE,
            note = staple.servingDescription,
            ingredients = staple.ingredients
        )
        repository.addFoodLogEntry(entry)
    }

    fun addManualEntry(
        name: String,
        calories: Int,
        proteinGrams: Float,
        carbsGrams: Float,
        fatGrams: Float,
        mealSlot: MealSlot,
        note: String = "",
        source: EntrySource = EntrySource.MANUAL,
        ingredients: List<com.mateoviscarra.cadence.data.MealIngredient> = emptyList()
    ) {
        val nowTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        val entry = FoodLogEntry(
            dateIso = _selectedDate.value,
            time = nowTime,
            mealSlot = mealSlot,
            name = name,
            calories = calories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            portionMultiplier = 1.0f,
            source = source,
            note = note,
            ingredients = ingredients
        )
        repository.addFoodLogEntry(entry)
    }

    fun updateEntry(entry: FoodLogEntry) {
        repository.updateFoodLogEntry(entry)
    }

    fun duplicateEntry(entry: FoodLogEntry, targetDateIso: String, targetSlot: MealSlot) {
        val nowTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        val copy = entry.copy(
            id = java.util.UUID.randomUUID().toString(),
            dateIso = targetDateIso,
            time = nowTime,
            mealSlot = targetSlot
        )
        repository.addFoodLogEntry(copy)
    }

    fun moveEntrySlot(entryId: String, newSlot: MealSlot) {
        val entry = allFoodLogs.value.firstOrNull { it.id == entryId } ?: return
        if (entry.mealSlot != newSlot) {
            repository.updateFoodLogEntry(entry.copy(mealSlot = newSlot))
        }
    }

    fun deleteEntry(entryId: String) {
        repository.deleteFoodLogEntry(entryId)
    }

    // --- Saved Meals / Staples ---
    fun saveMeal(meal: SavedMeal) {
        repository.saveMeal(meal)
    }

    fun deleteSavedMeal(mealId: String) {
        repository.deleteSavedMeal(mealId)
    }

    fun togglePinnedStaple(mealId: String) {
        repository.togglePinnedStaple(mealId)
    }

    // --- Weight Logging ---
    fun logWeight(weight: Float, unit: WeightUnit = WeightUnit.KG, dateIso: String = _selectedDate.value, note: String = "") {
        repository.logWeight(dateIso = dateIso, weight = weight, unit = unit, note = note)
    }

    fun deleteWeight(id: String) {
        repository.deleteWeightLog(id)
    }

    // --- Pills & Supplements ---
    fun saveSupplement(pill: SupplementPill) {
        repository.saveSupplement(pill)
    }

    fun deleteSupplement(pillId: String) {
        repository.deleteSupplement(pillId)
    }

    fun togglePillTaken(pill: SupplementPill, dateIso: String = _selectedDate.value) {
        repository.togglePillTaken(pill, dateIso)
    }

    fun updatePillTakenTime(pillLogId: String, newTime: String) {
        repository.updatePillTakenTime(pillLogId, newTime)
    }

    fun getMissedDatesForPill(pill: SupplementPill, lookbackDays: Int = 14): List<LocalDate> {
        val today = LocalDate.now()
        val createdDate = runCatching { LocalDate.parse(pill.createdAtDateIso) }.getOrDefault(today)
        val earliest = today.minusDays(lookbackDays.toLong())
        val startDate = if (createdDate.isAfter(earliest)) createdDate else earliest
        if (!startDate.isBefore(today)) return emptyList()

        val takenDates = allPillLogs.value
            .asSequence()
            .filter { it.pillId == pill.id }
            .map { it.dateIso }
            .toSet()

        val missed = mutableListOf<LocalDate>()
        var d = startDate
        while (d.isBefore(today)) {
            if (pill.isScheduledForDate(d) && d.toString() !in takenDates) {
                missed.add(d)
            }
            d = d.plusDays(1)
        }
        return missed.sortedDescending()
    }

    // --- Goals & Settings ---
    fun updateGoals(goals: NutritionGoals) {
        repository.updateGoals(goals)
    }

    fun updateAiPrompt(prompt: String) {
        repository.updateAiPrompt(prompt)
    }

    fun resetAiPromptToDefault() {
        repository.resetAiPromptToDefault()
    }

    fun updateHandScaleReference(ref: HandScaleReference) {
        repository.updateHandScaleReference(ref)
    }

    fun updateGeminiApiKey(key: String) {
        repository.updateGeminiApiKey(key)
    }

    // --- AI Nutrition Scanner & Menu Coach (process-wide coordinator so work survives rotation & backgrounding) ---
    val aiScanState: StateFlow<AiScanUiState> = AiAnalysisCoordinator.aiScanState
    val menuCoachState: StateFlow<MenuCoachUiState> = AiAnalysisCoordinator.menuCoachState

    fun openScanSheet() {
        AiAnalysisCoordinator.openScanSheet(handScaleRef.value.enabled)
    }

    fun dismissScanSheet() {
        AiAnalysisCoordinator.dismissScanSheet()
    }

    fun setScanCameraTempUri(uri: Uri?) {
        AiAnalysisCoordinator.setScanCameraTempUri(uri)
    }

    fun onScanCameraResult(success: Boolean) {
        AiAnalysisCoordinator.onScanCameraResult(success)
    }

    fun onScanGalleryResult(uris: List<Uri>) {
        AiAnalysisCoordinator.onScanGalleryResult(uris)
    }

    fun removeScanUri(uri: Uri) {
        AiAnalysisCoordinator.removeScanUri(uri)
    }

    fun clearScanUris() {
        AiAnalysisCoordinator.clearScanUris()
    }

    fun updateScanUserNote(note: String) {
        AiAnalysisCoordinator.updateScanUserNote(note)
    }

    fun toggleScanHandScale() {
        AiAnalysisCoordinator.toggleScanHandScale()
    }

    fun setScanDeepAnalysis(enabled: Boolean) {
        AiAnalysisCoordinator.setScanDeepAnalysis(enabled)
    }

    fun moveScanToBackground() {
        AiAnalysisCoordinator.moveScanToBackground()
    }

    fun bringScanToForeground() {
        AiAnalysisCoordinator.bringScanToForeground()
    }

    fun cancelScanAnalysis() {
        AiAnalysisCoordinator.cancelScanAnalysis(getApplication())
    }

    fun dismissScannedResult() {
        AiAnalysisCoordinator.dismissScannedResult()
    }

    fun dismissScanError() {
        AiAnalysisCoordinator.dismissScanError()
    }

    fun runAiAnalysis() {
        val state = aiScanState.value
        val currentHandRef = handScaleRef.value
        val handInstruction = if (state.useHandScale && state.selectedUris.isNotEmpty() && currentHandRef.hasAnyMeasurements()) {
            currentHandRef.copy(enabled = true).buildPromptInstruction()
        } else {
            ""
        }
        AiAnalysisCoordinator.runAiAnalysis(
            context = getApplication(),
            apiKey = geminiApiKey.value,
            systemPrompt = aiPrompt.value,
            handScaleInstruction = handInstruction
        )
    }

    fun escalateScanToDeepAnalysis() {
        AiAnalysisCoordinator.escalateScanToDeepAnalysis(
            context = getApplication(),
            apiKey = geminiApiKey.value,
            systemPrompt = aiPrompt.value
        )
    }

    fun sendScanFollowUp(userMessage: String) {
        AiAnalysisCoordinator.sendScanFollowUp(
            context = getApplication(),
            apiKey = geminiApiKey.value,
            systemPrompt = aiPrompt.value,
            userMessage = userMessage
        )
    }

    fun retryLastScan(forceFast: Boolean = false) {
        AiAnalysisCoordinator.retryLastScan(
            context = getApplication(),
            apiKey = geminiApiKey.value,
            systemPrompt = aiPrompt.value,
            forceFast = forceFast
        )
    }

    fun openMenuCoachSheet() {
        AiAnalysisCoordinator.openMenuCoachSheet()
    }

    fun dismissMenuCoachSheet() {
        AiAnalysisCoordinator.dismissMenuCoachSheet()
    }

    fun setMenuCameraTempUri(uri: Uri?) {
        AiAnalysisCoordinator.setMenuCameraTempUri(uri)
    }

    fun onMenuCameraResult(success: Boolean) {
        AiAnalysisCoordinator.onMenuCameraResult(success)
    }

    fun onMenuGalleryResult(uris: List<Uri>) {
        AiAnalysisCoordinator.onMenuGalleryResult(uris)
    }

    fun removeMenuUri(uri: Uri) {
        AiAnalysisCoordinator.removeMenuUri(uri)
    }

    fun clearMenuUris() {
        AiAnalysisCoordinator.clearMenuUris()
    }

    fun updateMenuUserText(text: String) {
        AiAnalysisCoordinator.updateMenuUserText(text)
    }

    fun setMenuDeepAnalysis(enabled: Boolean) {
        AiAnalysisCoordinator.setMenuDeepAnalysis(enabled)
    }

    fun moveMenuToBackground() {
        AiAnalysisCoordinator.moveMenuToBackground()
    }

    fun bringMenuToForeground() {
        AiAnalysisCoordinator.bringMenuToForeground()
    }

    fun cancelMenuAnalysis() {
        AiAnalysisCoordinator.cancelMenuAnalysis(getApplication())
    }

    fun dismissMenuAdviceResult() {
        AiAnalysisCoordinator.dismissMenuAdviceResult()
    }

    fun dismissMenuError() {
        AiAnalysisCoordinator.dismissMenuError()
    }

    fun runMenuAdviceAnalysis() {
        val remainingCal = (goals.value.calorieTarget - currentDayTotals.value.totalCalories).coerceAtLeast(0)
        val remainingProt = (goals.value.proteinTargetGrams - currentDayTotals.value.totalProtein).coerceAtLeast(0f)
        AiAnalysisCoordinator.runMenuAdviceAnalysis(
            context = getApplication(),
            apiKey = geminiApiKey.value,
            userProfile = userProfile.value,
            goals = goals.value,
            remainingCalories = remainingCal,
            remainingProtein = remainingProt
        )
    }

    fun retryLastMenuAdvice(forceFast: Boolean = false) {
        val remainingCal = (goals.value.calorieTarget - currentDayTotals.value.totalCalories).coerceAtLeast(0)
        val remainingProt = (goals.value.proteinTargetGrams - currentDayTotals.value.totalProtein).coerceAtLeast(0f)
        AiAnalysisCoordinator.retryLastMenuAdvice(
            context = getApplication(),
            apiKey = geminiApiKey.value,
            userProfile = userProfile.value,
            goals = goals.value,
            remainingCalories = remainingCal,
            remainingProtein = remainingProt,
            forceFast = forceFast
        )
    }
}
