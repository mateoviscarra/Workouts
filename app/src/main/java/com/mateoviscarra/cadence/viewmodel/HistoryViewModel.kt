package com.mateoviscarra.cadence.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.mateoviscarra.cadence.data.PersonalRecord
import com.mateoviscarra.cadence.data.WorkoutHistoryRepository
import com.mateoviscarra.cadence.data.WorkoutSessionRecord
import kotlinx.coroutines.flow.StateFlow

class HistoryViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: WorkoutHistoryRepository = WorkoutHistoryRepository(application)
) : AndroidViewModel(application) {

    val sessions: StateFlow<List<WorkoutSessionRecord>> = repository.sessions
    val personalRecords: StateFlow<Map<String, PersonalRecord>> = repository.personalRecords

    fun recordSession(session: WorkoutSessionRecord): WorkoutSessionRecord =
        repository.recordSession(session)

    fun updateSession(session: WorkoutSessionRecord) =
        repository.updateSession(session)

    fun deleteSession(sessionId: String) =
        repository.deleteSession(sessionId)

    fun addOrUpdatePR(pr: PersonalRecord) =
        repository.addOrUpdatePR(pr)

    fun deletePR(exerciseId: String) =
        repository.deletePR(exerciseId)

    fun getPR(exerciseId: String): PersonalRecord? =
        repository.getPR(exerciseId)
}

