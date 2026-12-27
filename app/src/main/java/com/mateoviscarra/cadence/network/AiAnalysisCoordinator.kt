package com.mateoviscarra.cadence.network

import android.content.Context
import android.net.Uri
import com.mateoviscarra.cadence.data.NutritionGoals
import com.mateoviscarra.cadence.data.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class FailedScanAction {
    data object Initial : FailedScanAction()
    data object EscalateDeep : FailedScanAction()
    data class FollowUp(val userMessage: String) : FailedScanAction()
}

data class AiScanUiState(
    val showSheet: Boolean = false,
    val selectedUris: List<Uri> = emptyList(),
    val userNote: String = "",
    val useHandScale: Boolean = true,
    val deepAnalysis: Boolean = false,
    val isAnalyzing: Boolean = false,
    val isRefining: Boolean = false,
    val backgroundMode: Boolean = false,
    val statusText: String = "",
    val scannedResult: FoodScanResult? = null,
    val errorMessage: String? = null,
    val failedAction: FailedScanAction? = null,
    val lastAttemptWasDeep: Boolean = false,
    val cameraTempUri: Uri? = null,
    val lastAnalyzedUris: List<Uri> = emptyList(),
    val lastAnalyzedNote: String = "",
    val lastHandScaleInstruction: String = "",
    val conversationTurns: List<FoodScanTurn> = emptyList(),
    val followUpHistory: List<Pair<String, String>> = emptyList()
)

data class MenuCoachUiState(
    val showSheet: Boolean = false,
    val selectedUris: List<Uri> = emptyList(),
    val userText: String = "",
    val deepAnalysis: Boolean = false,
    val isAnalyzing: Boolean = false,
    val backgroundMode: Boolean = false,
    val statusText: String = "",
    val adviceResult: String? = null,
    val errorMessage: String? = null,
    val canRetry: Boolean = false,
    val lastAttemptWasDeep: Boolean = false,
    val lastAnalyzedUris: List<Uri> = emptyList(),
    val lastAnalyzedText: String = "",
    val cameraTempUri: Uri? = null
)

object AiAnalysisCoordinator {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _aiScanState = MutableStateFlow(AiScanUiState())
    val aiScanState: StateFlow<AiScanUiState> = _aiScanState.asStateFlow()

    private val _menuCoachState = MutableStateFlow(MenuCoachUiState())
    val menuCoachState: StateFlow<MenuCoachUiState> = _menuCoachState.asStateFlow()

    private val _openNutritionEvent = MutableStateFlow(0L)
    val openNutritionEvent: StateFlow<Long> = _openNutritionEvent.asStateFlow()

    @Volatile
    var isAppInForeground: Boolean = true

    private var scanJob: Job? = null
    private var menuJob: Job? = null

    fun requestOpenNutrition() {
        _openNutritionEvent.value = System.currentTimeMillis()
        // If user returns from notification while running in background, show progress modal again
        if (_aiScanState.value.isAnalyzing) {
            _aiScanState.update { it.copy(backgroundMode = false) }
        }
        if (_menuCoachState.value.isAnalyzing) {
            _menuCoachState.update { it.copy(backgroundMode = false) }
        }
    }

    fun consumeOpenNutritionEvent() {
        _openNutritionEvent.value = 0L
    }

    private fun updateForegroundServiceState(appContext: Context, latestStatus: String? = null) {
        val scanActive = _aiScanState.value.isAnalyzing || _aiScanState.value.isRefining
        val menuActive = _menuCoachState.value.isAnalyzing
        if (scanActive || menuActive) {
            val status = latestStatus
                ?: _aiScanState.value.statusText.takeIf { scanActive && it.isNotBlank() }
                ?: _menuCoachState.value.statusText.takeIf { menuActive && it.isNotBlank() }
                ?: "Analyzing with Gemini AI..."
            AiAnalysisForegroundService.updateNotification(appContext, status)
        } else {
            AiAnalysisForegroundService.stop(appContext)
        }
    }

    fun onForegroundServiceTimeout(context: Context) {
        val appContext = context.applicationContext
        val hadScan = _aiScanState.value.isAnalyzing || _aiScanState.value.isRefining
        val hadMenu = _menuCoachState.value.isAnalyzing
        scanJob?.cancel()
        menuJob?.cancel()
        scanJob = null
        menuJob = null

        if (hadScan) {
            _aiScanState.update {
                it.copy(
                    isAnalyzing = false,
                    isRefining = false,
                    backgroundMode = false,
                    statusText = "",
                    errorMessage = "Analysis took too long and was stopped by Android. Tap Retry or Try Fast."
                )
            }
        }
        if (hadMenu) {
            _menuCoachState.update {
                it.copy(
                    isAnalyzing = false,
                    backgroundMode = false,
                    statusText = "",
                    errorMessage = "Menu Coach took too long and was stopped by Android. Tap Retry or Try Fast."
                )
            }
        }
        if ((hadScan || hadMenu) && !isAppInForeground) {
            AiAnalysisForegroundService.postResultNotification(
                appContext,
                title = "AI Analysis Timed Out",
                body = "Tap to open Cadence and retry.",
                isError = true
            )
        }
    }

    // --- AI Nutrition Scanner ---

    fun openScanSheet(handScaleEnabled: Boolean) {
        _aiScanState.update {
            it.copy(
                showSheet = true,
                useHandScale = handScaleEnabled,
                deepAnalysis = false
            )
        }
    }

    fun dismissScanSheet() {
        _aiScanState.update { it.copy(showSheet = false) }
    }

    fun setScanCameraTempUri(uri: Uri?) {
        _aiScanState.update { it.copy(cameraTempUri = uri) }
    }

    fun onScanCameraResult(success: Boolean) {
        val uri = _aiScanState.value.cameraTempUri
        if (success && uri != null) {
            _aiScanState.update {
                it.copy(
                    selectedUris = it.selectedUris + uri,
                    showSheet = true,
                    cameraTempUri = null
                )
            }
        }
    }

    fun onScanGalleryResult(uris: List<Uri>) {
        if (uris.isNotEmpty()) {
            _aiScanState.update {
                it.copy(
                    selectedUris = (it.selectedUris + uris).distinct(),
                    showSheet = true
                )
            }
        }
    }

    fun removeScanUri(uri: Uri) {
        _aiScanState.update { it.copy(selectedUris = it.selectedUris.filterNot { item -> item == uri }) }
    }

    fun clearScanUris() {
        _aiScanState.update { it.copy(selectedUris = emptyList()) }
    }

    fun updateScanUserNote(note: String) {
        _aiScanState.update { it.copy(userNote = note) }
    }

    fun toggleScanHandScale() {
        _aiScanState.update { it.copy(useHandScale = !it.useHandScale) }
    }

    fun setScanDeepAnalysis(enabled: Boolean) {
        _aiScanState.update { it.copy(deepAnalysis = enabled) }
    }

    fun moveScanToBackground() {
        _aiScanState.update { it.copy(backgroundMode = true) }
    }

    fun bringScanToForeground() {
        _aiScanState.update { it.copy(backgroundMode = false) }
    }

    fun cancelScanAnalysis(context: Context) {
        scanJob?.cancel()
        scanJob = null
        _aiScanState.update {
            it.copy(
                isAnalyzing = false,
                isRefining = false,
                backgroundMode = false,
                statusText = "",
                showSheet = it.scannedResult == null && (it.selectedUris.isNotEmpty() || it.userNote.isNotBlank())
            )
        }
        updateForegroundServiceState(context.applicationContext)
    }

    fun dismissScannedResult() {
        scanJob?.cancel()
        scanJob = null
        _aiScanState.update {
            it.copy(
                scannedResult = null,
                deepAnalysis = false,
                isRefining = false,
                backgroundMode = false,
                statusText = "",
                failedAction = null,
                lastAnalyzedUris = emptyList(),
                lastAnalyzedNote = "",
                lastHandScaleInstruction = "",
                conversationTurns = emptyList(),
                followUpHistory = emptyList()
            )
        }
    }

    fun dismissScanError() {
        _aiScanState.update {
            val shouldReopen = it.scannedResult == null && (it.selectedUris.isNotEmpty() || it.userNote.isNotBlank())
            it.copy(
                errorMessage = null,
                failedAction = null,
                backgroundMode = false,
                showSheet = if (shouldReopen) true else it.showSheet
            )
        }
    }

    fun runAiAnalysis(
        context: Context,
        apiKey: String,
        systemPrompt: String,
        handScaleInstruction: String,
        overrideUris: List<Uri>? = null,
        overrideNote: String? = null,
        overrideDeep: Boolean? = null
    ) {
        val state = _aiScanState.value
        val snapshotUris = overrideUris ?: state.selectedUris
        val snapshotNote = overrideNote ?: state.userNote
        val snapshotDeep = overrideDeep ?: state.deepAnalysis
        if (state.isAnalyzing || (snapshotUris.isEmpty() && snapshotNote.isBlank())) return

        val appContext = context.applicationContext
        val initialStatus = if (snapshotDeep) {
            "Starting Deep Analysis..."
        } else {
            "Analyzing meal with Gemini..."
        }

        _aiScanState.update {
            it.copy(
                showSheet = false,
                isAnalyzing = true,
                isRefining = false,
                backgroundMode = false,
                statusText = initialStatus,
                errorMessage = null,
                failedAction = null,
                deepAnalysis = snapshotDeep,
                lastAttemptWasDeep = snapshotDeep,
                lastAnalyzedUris = snapshotUris,
                lastAnalyzedNote = snapshotNote,
                lastHandScaleInstruction = handScaleInstruction
            )
        }

        AiAnalysisForegroundService.start(appContext, initialStatus)
        val visionClient = GeminiVisionClient(appContext)

        scanJob?.cancel()
        scanJob = scope.launch {
            try {
                val result = visionClient.analyzeFoodImages(
                    imageUris = snapshotUris,
                    apiKey = apiKey,
                    systemPrompt = systemPrompt,
                    userNote = snapshotNote,
                    handScaleInstruction = handScaleInstruction,
                    deepAnalysis = snapshotDeep,
                    onStatusUpdate = { status ->
                        _aiScanState.update { it.copy(statusText = status) }
                        AiAnalysisForegroundService.updateNotification(appContext, status)
                    }
                )
                if (result.isSuccess) {
                    val scanResult = result.getOrNull()
                    val initialTurns = scanResult?.rawJson?.takeIf { it.isNotBlank() }?.let {
                        listOf(FoodScanTurn(role = "model", text = it))
                    } ?: emptyList()
                    _aiScanState.update {
                        it.copy(
                            isAnalyzing = false,
                            isRefining = false,
                            backgroundMode = false,
                            statusText = "",
                            scannedResult = scanResult,
                            selectedUris = emptyList(),
                            userNote = "",
                            failedAction = null,
                            lastAnalyzedUris = snapshotUris,
                            lastAnalyzedNote = snapshotNote,
                            lastHandScaleInstruction = handScaleInstruction,
                            conversationTurns = initialTurns,
                            followUpHistory = emptyList()
                        )
                    }
                    if (!isAppInForeground && scanResult != null) {
                        AiAnalysisForegroundService.postResultNotification(
                            appContext,
                            title = "Meal Estimate Ready",
                            body = "${scanResult.mealName} — ${scanResult.calories} kcal. Tap to review & log."
                        )
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Unknown error"
                    _aiScanState.update {
                        it.copy(
                            isAnalyzing = false,
                            isRefining = false,
                            backgroundMode = false,
                            statusText = "",
                            errorMessage = msg,
                            failedAction = FailedScanAction.Initial
                        )
                    }
                    if (!isAppInForeground) {
                        AiAnalysisForegroundService.postResultNotification(
                            appContext,
                            title = "AI Scan Failed",
                            body = "Tap to open Cadence and retry. ($msg)",
                            isError = true
                        )
                    }
                }
            } catch (_: CancellationException) {
                // Cancelled explicitly by user or timeout handler
            } finally {
                updateForegroundServiceState(appContext)
            }
        }
    }

    fun escalateScanToDeepAnalysis(
        context: Context,
        apiKey: String,
        systemPrompt: String
    ) {
        val state = _aiScanState.value
        if (state.isAnalyzing || state.isRefining) return
        if (state.lastAnalyzedUris.isEmpty() && state.lastAnalyzedNote.isBlank()) return

        val appContext = context.applicationContext
        val initialStatus = "Re-running with Deep Analysis..."
        _aiScanState.update {
            it.copy(
                isRefining = true,
                statusText = initialStatus,
                errorMessage = null,
                failedAction = null,
                lastAttemptWasDeep = true
            )
        }
        AiAnalysisForegroundService.start(appContext, initialStatus)
        val visionClient = GeminiVisionClient(appContext)

        scanJob?.cancel()
        scanJob = scope.launch {
            try {
                val result = visionClient.analyzeFoodImages(
                    imageUris = state.lastAnalyzedUris,
                    apiKey = apiKey,
                    systemPrompt = systemPrompt,
                    userNote = state.lastAnalyzedNote,
                    handScaleInstruction = state.lastHandScaleInstruction,
                    deepAnalysis = true,
                    onStatusUpdate = { status ->
                        _aiScanState.update { it.copy(statusText = status) }
                        AiAnalysisForegroundService.updateNotification(appContext, status)
                    }
                )
                if (result.isSuccess) {
                    val scanResult = result.getOrNull()
                    val resetTurns = scanResult?.rawJson?.takeIf { it.isNotBlank() }?.let {
                        listOf(FoodScanTurn(role = "model", text = it))
                    } ?: emptyList()
                    _aiScanState.update {
                        it.copy(
                            deepAnalysis = true,
                            isRefining = false,
                            backgroundMode = false,
                            statusText = "",
                            scannedResult = scanResult,
                            failedAction = null,
                            conversationTurns = resetTurns,
                            followUpHistory = emptyList()
                        )
                    }
                    if (!isAppInForeground && scanResult != null) {
                        AiAnalysisForegroundService.postResultNotification(
                            appContext,
                            title = "Deep Analysis Ready",
                            body = "${scanResult.mealName} — ${scanResult.calories} kcal. Tap to review."
                        )
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Unknown error"
                    _aiScanState.update {
                        it.copy(
                            isRefining = false,
                            statusText = "",
                            errorMessage = msg,
                            failedAction = FailedScanAction.EscalateDeep
                        )
                    }
                    if (!isAppInForeground) {
                        AiAnalysisForegroundService.postResultNotification(
                            appContext,
                            title = "Deep Analysis Failed",
                            body = "Tap to open Cadence and retry. ($msg)",
                            isError = true
                        )
                    }
                }
            } catch (_: CancellationException) {
            } finally {
                updateForegroundServiceState(appContext)
            }
        }
    }

    fun sendScanFollowUp(
        context: Context,
        apiKey: String,
        systemPrompt: String,
        userMessage: String,
        deepAnalysis: Boolean = true
    ) {
        val trimmed = userMessage.trim()
        val state = _aiScanState.value
        if (trimmed.isEmpty() || state.isAnalyzing || state.isRefining) return
        if (state.lastAnalyzedUris.isEmpty() && state.lastAnalyzedNote.isBlank()) return

        val followUpPrompt = buildString {
            append("The user provided a follow-up correction or question about your previous estimate:\n")
            append("\"").append(trimmed).append("\"\n\n")
            append("Please revise your estimate accordingly. Keep 'mealName' concise (1-3 words max), update calories, proteinGrams, carbsGrams, fatGrams, servingDescription, and notes, and explain what changed clearly in 'detailedReasoning'. ")
            append("Return strictly JSON matching the same schema including 'detailedReasoning'.")
        }
        val updatedTurns = state.conversationTurns + FoodScanTurn(role = "user", text = followUpPrompt)
        val appContext = context.applicationContext
        val initialStatus = "Refining estimate with Gemini..."

        _aiScanState.update {
            it.copy(
                isRefining = true,
                statusText = initialStatus,
                errorMessage = null,
                failedAction = null,
                lastAttemptWasDeep = deepAnalysis
            )
        }
        AiAnalysisForegroundService.start(appContext, initialStatus)
        val visionClient = GeminiVisionClient(appContext)

        scanJob?.cancel()
        scanJob = scope.launch {
            try {
                val result = visionClient.analyzeFoodImages(
                    imageUris = state.lastAnalyzedUris,
                    apiKey = apiKey,
                    systemPrompt = systemPrompt,
                    userNote = state.lastAnalyzedNote,
                    handScaleInstruction = state.lastHandScaleInstruction,
                    deepAnalysis = deepAnalysis,
                    conversationHistory = updatedTurns,
                    onStatusUpdate = { status ->
                        _aiScanState.update { it.copy(statusText = status) }
                        AiAnalysisForegroundService.updateNotification(appContext, status)
                    }
                )
                if (result.isSuccess) {
                    val newResult = result.getOrNull()
                    if (newResult != null) {
                        val explanation = newResult.detailedReasoning.ifBlank { newResult.notes }
                        val newTurns = if (newResult.rawJson.isNotBlank()) {
                            updatedTurns + FoodScanTurn(role = "model", text = newResult.rawJson)
                        } else {
                            updatedTurns
                        }
                        _aiScanState.update {
                            it.copy(
                                deepAnalysis = deepAnalysis,
                                isRefining = false,
                                backgroundMode = false,
                                statusText = "",
                                scannedResult = newResult,
                                failedAction = null,
                                conversationTurns = newTurns,
                                followUpHistory = it.followUpHistory + (trimmed to explanation)
                            )
                        }
                        if (!isAppInForeground) {
                            AiAnalysisForegroundService.postResultNotification(
                                appContext,
                                title = "Updated Meal Estimate Ready",
                                body = "${newResult.mealName} — ${newResult.calories} kcal. Tap to review."
                            )
                        }
                    } else {
                        _aiScanState.update { it.copy(isRefining = false, statusText = "") }
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Unknown error"
                    _aiScanState.update {
                        it.copy(
                            isRefining = false,
                            statusText = "",
                            errorMessage = msg,
                            failedAction = FailedScanAction.FollowUp(trimmed)
                        )
                    }
                    if (!isAppInForeground) {
                        AiAnalysisForegroundService.postResultNotification(
                            appContext,
                            title = "Refinement Failed",
                            body = "Tap to open Cadence and retry. ($msg)",
                            isError = true
                        )
                    }
                }
            } catch (_: CancellationException) {
            } finally {
                updateForegroundServiceState(appContext)
            }
        }
    }

    fun retryLastScan(
        context: Context,
        apiKey: String,
        systemPrompt: String,
        forceFast: Boolean = false
    ) {
        val state = _aiScanState.value
        val action = state.failedAction ?: FailedScanAction.Initial
        _aiScanState.update { it.copy(errorMessage = null, failedAction = null) }

        when (action) {
            FailedScanAction.Initial -> {
                val uris = state.lastAnalyzedUris.ifEmpty { state.selectedUris }
                val note = state.lastAnalyzedNote.ifEmpty { state.userNote }
                val useDeep = if (forceFast) false else state.lastAttemptWasDeep
                runAiAnalysis(
                    context = context,
                    apiKey = apiKey,
                    systemPrompt = systemPrompt,
                    handScaleInstruction = state.lastHandScaleInstruction,
                    overrideUris = uris,
                    overrideNote = note,
                    overrideDeep = useDeep
                )
            }
            FailedScanAction.EscalateDeep -> {
                if (forceFast) {
                    runAiAnalysis(
                        context = context,
                        apiKey = apiKey,
                        systemPrompt = systemPrompt,
                        handScaleInstruction = state.lastHandScaleInstruction,
                        overrideUris = state.lastAnalyzedUris,
                        overrideNote = state.lastAnalyzedNote,
                        overrideDeep = false
                    )
                } else {
                    escalateScanToDeepAnalysis(context, apiKey, systemPrompt)
                }
            }
            is FailedScanAction.FollowUp -> {
                sendScanFollowUp(
                    context = context,
                    apiKey = apiKey,
                    systemPrompt = systemPrompt,
                    userMessage = action.userMessage,
                    deepAnalysis = !forceFast
                )
            }
        }
    }

    // --- Menu Coach ("What Should I Order?") ---

    fun openMenuCoachSheet() {
        _menuCoachState.update { it.copy(showSheet = true, deepAnalysis = false) }
    }

    fun dismissMenuCoachSheet() {
        _menuCoachState.update { it.copy(showSheet = false) }
    }

    fun setMenuCameraTempUri(uri: Uri?) {
        _menuCoachState.update { it.copy(cameraTempUri = uri) }
    }

    fun onMenuCameraResult(success: Boolean) {
        val uri = _menuCoachState.value.cameraTempUri
        if (success && uri != null) {
            _menuCoachState.update {
                it.copy(
                    selectedUris = it.selectedUris + uri,
                    showSheet = true,
                    cameraTempUri = null
                )
            }
        }
    }

    fun onMenuGalleryResult(uris: List<Uri>) {
        if (uris.isNotEmpty()) {
            _menuCoachState.update {
                it.copy(
                    selectedUris = (it.selectedUris + uris).distinct(),
                    showSheet = true
                )
            }
        }
    }

    fun removeMenuUri(uri: Uri) {
        _menuCoachState.update { it.copy(selectedUris = it.selectedUris.filterNot { item -> item == uri }) }
    }

    fun clearMenuUris() {
        _menuCoachState.update { it.copy(selectedUris = emptyList()) }
    }

    fun updateMenuUserText(text: String) {
        _menuCoachState.update { it.copy(userText = text) }
    }

    fun setMenuDeepAnalysis(enabled: Boolean) {
        _menuCoachState.update { it.copy(deepAnalysis = enabled) }
    }

    fun moveMenuToBackground() {
        _menuCoachState.update { it.copy(backgroundMode = true) }
    }

    fun bringMenuToForeground() {
        _menuCoachState.update { it.copy(backgroundMode = false) }
    }

    fun cancelMenuAnalysis(context: Context) {
        menuJob?.cancel()
        menuJob = null
        _menuCoachState.update {
            it.copy(
                isAnalyzing = false,
                backgroundMode = false,
                statusText = "",
                showSheet = it.selectedUris.isNotEmpty() || it.userText.isNotBlank()
            )
        }
        updateForegroundServiceState(context.applicationContext)
    }

    fun dismissMenuAdviceResult() {
        _menuCoachState.update { it.copy(adviceResult = null, deepAnalysis = false, statusText = "") }
    }

    fun dismissMenuError() {
        _menuCoachState.update {
            val shouldReopen = it.selectedUris.isNotEmpty() || it.userText.isNotBlank()
            it.copy(
                errorMessage = null,
                canRetry = false,
                backgroundMode = false,
                showSheet = if (shouldReopen) true else it.showSheet
            )
        }
    }

    fun runMenuAdviceAnalysis(
        context: Context,
        apiKey: String,
        userProfile: UserProfile,
        goals: NutritionGoals,
        remainingCalories: Int,
        remainingProtein: Float,
        overrideUris: List<Uri>? = null,
        overrideText: String? = null,
        overrideDeep: Boolean? = null
    ) {
        val state = _menuCoachState.value
        val snapshotUris = overrideUris ?: state.selectedUris
        val snapshotText = overrideText ?: state.userText
        val snapshotDeep = overrideDeep ?: state.deepAnalysis
        if (state.isAnalyzing || (snapshotUris.isEmpty() && snapshotText.isBlank())) return

        val appContext = context.applicationContext
        val initialStatus = if (snapshotDeep) {
            "Starting Menu Coach Deep Analysis..."
        } else {
            "Consulting Menu Coach..."
        }

        _menuCoachState.update {
            it.copy(
                showSheet = false,
                isAnalyzing = true,
                backgroundMode = false,
                statusText = initialStatus,
                errorMessage = null,
                canRetry = false,
                deepAnalysis = snapshotDeep,
                lastAttemptWasDeep = snapshotDeep,
                lastAnalyzedUris = snapshotUris,
                lastAnalyzedText = snapshotText
            )
        }
        AiAnalysisForegroundService.start(appContext, initialStatus)
        val visionClient = GeminiVisionClient(appContext)

        menuJob?.cancel()
        menuJob = scope.launch {
            try {
                val result = visionClient.askMenuAdvice(
                    imageUris = snapshotUris,
                    menuText = snapshotText,
                    userProfile = userProfile,
                    goals = goals,
                    remainingCalories = remainingCalories,
                    remainingProtein = remainingProtein,
                    apiKey = apiKey,
                    deepAnalysis = snapshotDeep,
                    onStatusUpdate = { status ->
                        _menuCoachState.update { it.copy(statusText = status) }
                        AiAnalysisForegroundService.updateNotification(appContext, status)
                    }
                )
                if (result.isSuccess) {
                    val advice = result.getOrNull()
                    _menuCoachState.update {
                        it.copy(
                            isAnalyzing = false,
                            backgroundMode = false,
                            statusText = "",
                            adviceResult = advice,
                            selectedUris = emptyList(),
                            userText = "",
                            canRetry = false
                        )
                    }
                    if (!isAppInForeground && !advice.isNullOrBlank()) {
                        AiAnalysisForegroundService.postResultNotification(
                            appContext,
                            title = "Menu Coach Ready",
                            body = "Your restaurant recommendation is ready. Tap to view."
                        )
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Unknown error"
                    _menuCoachState.update {
                        it.copy(
                            isAnalyzing = false,
                            backgroundMode = false,
                            statusText = "",
                            errorMessage = msg,
                            canRetry = true
                        )
                    }
                    if (!isAppInForeground) {
                        AiAnalysisForegroundService.postResultNotification(
                            appContext,
                            title = "Menu Coach Failed",
                            body = "Tap to open Cadence and retry. ($msg)",
                            isError = true
                        )
                    }
                }
            } catch (_: CancellationException) {
            } finally {
                updateForegroundServiceState(appContext)
            }
        }
    }

    fun retryLastMenuAdvice(
        context: Context,
        apiKey: String,
        userProfile: UserProfile,
        goals: NutritionGoals,
        remainingCalories: Int,
        remainingProtein: Float,
        forceFast: Boolean = false
    ) {
        val state = _menuCoachState.value
        val uris = state.lastAnalyzedUris.ifEmpty { state.selectedUris }
        val text = state.lastAnalyzedText.ifEmpty { state.userText }
        val useDeep = if (forceFast) false else state.lastAttemptWasDeep
        _menuCoachState.update { it.copy(errorMessage = null, canRetry = false) }
        runMenuAdviceAnalysis(
            context = context,
            apiKey = apiKey,
            userProfile = userProfile,
            goals = goals,
            remainingCalories = remainingCalories,
            remainingProtein = remainingProtein,
            overrideUris = uris,
            overrideText = text,
            overrideDeep = useDeep
        )
    }
}
