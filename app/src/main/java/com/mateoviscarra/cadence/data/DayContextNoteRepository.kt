package com.mateoviscarra.cadence.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val TAG = "DayContextNoteRepo"
private const val PREFS_NAME = "day_context_notes_prefs"
private const val KEY_NOTES = "day_context_notes_json"

class DayContextNoteRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _notes = MutableStateFlow<List<DayContextNote>>(emptyList())
    val notes: StateFlow<List<DayContextNote>> = _notes.asStateFlow()

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == KEY_NOTES) {
            reloadFromPrefs()
        }
    }

    init {
        reloadFromPrefs()
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
    }

    fun reloadFromPrefs() {
        val raw = prefs.getString(KEY_NOTES, null)
        if (raw.isNullOrBlank()) {
            _notes.value = emptyList()
            return
        }
        runCatching { parseNotes(JSONArray(raw)) }
            .onSuccess { _notes.value = sortNotes(it) }
            .onFailure { Log.e(TAG, "Failed to parse day context notes", it) }
    }

    fun upsertNote(note: DayContextNote) {
        val normalized = if (note.endDateIso < note.startDateIso) {
            note.copy(startDateIso = note.endDateIso, endDateIso = note.startDateIso)
        } else {
            note
        }
        val current = _notes.value.toMutableList()
        val idx = current.indexOfFirst { it.id == normalized.id }
        if (idx >= 0) {
            current[idx] = normalized
        } else {
            current.add(normalized)
        }
        val sorted = sortNotes(current)
        _notes.value = sorted
        persistNotes(sorted)
    }

    fun deleteNote(id: String) {
        val updated = _notes.value.filterNot { it.id == id }
        _notes.value = updated
        persistNotes(updated)
    }

    fun notesForDate(dateIso: String): List<DayContextNote> =
        _notes.value.filter { it.coversDate(dateIso) }

    fun exportJsonArray(): JSONArray {
        val arr = JSONArray()
        _notes.value.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("startDateIso", n.startDateIso)
                    put("endDateIso", n.endDateIso)
                    put("title", n.title)
                    put("note", n.note)
                    put("category", n.category.name)
                }
            )
        }
        return arr
    }

    fun importJsonArray(arr: JSONArray) {
        val imported = sortNotes(parseNotes(arr))
        _notes.value = imported
        persistNotes(imported)
    }

    private fun persistNotes(list: List<DayContextNote>) {
        prefs.edit().putString(KEY_NOTES, exportJsonArrayFromList(list).toString()).apply()
    }

    private fun exportJsonArrayFromList(list: List<DayContextNote>): JSONArray {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("startDateIso", n.startDateIso)
                    put("endDateIso", n.endDateIso)
                    put("title", n.title)
                    put("note", n.note)
                    put("category", n.category.name)
                }
            )
        }
        return arr
    }

    private fun parseNotes(arr: JSONArray): List<DayContextNote> {
        val list = mutableListOf<DayContextNote>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val start = obj.optString("startDateIso", "").trim()
            if (start.isBlank()) continue
            val end = obj.optString("endDateIso", start).trim().ifBlank { start }
            val catStr = obj.optString("category", ContextNoteCategory.GENERAL.name)
            val category = runCatching { ContextNoteCategory.valueOf(catStr) }
                .getOrDefault(ContextNoteCategory.GENERAL)
            val title = obj.optString("title", "").trim().ifBlank { category.displayName }
            val (normStart, normEnd) = if (end < start) end to start else start to end
            list.add(
                DayContextNote(
                    id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() },
                    startDateIso = normStart,
                    endDateIso = normEnd,
                    title = title,
                    note = obj.optString("note", "").trim(),
                    category = category
                )
            )
        }
        return list
    }

    private fun sortNotes(list: List<DayContextNote>): List<DayContextNote> =
        list.sortedWith(compareByDescending<DayContextNote> { it.startDateIso }.thenByDescending { it.endDateIso })
}
