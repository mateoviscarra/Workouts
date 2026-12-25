package com.mateoviscarra.cadence.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

enum class ContextNoteCategory(val displayName: String) {
    VACATION("Vacation / Travel"),
    REST_RECOVERY("Rest / Deload"),
    ILLNESS_INJURY("Illness / Injury"),
    LIFE_EVENT("Life / Schedule"),
    GENERAL("General Note")
}

data class DayContextNote(
    val id: String = UUID.randomUUID().toString(),
    val startDateIso: String, // "YYYY-MM-DD"
    val endDateIso: String = startDateIso, // "YYYY-MM-DD" (equals startDateIso for single-day)
    val title: String,
    val note: String = "",
    val category: ContextNoteCategory = ContextNoteCategory.GENERAL
) {
    val isRange: Boolean
        get() = startDateIso != endDateIso

    fun coversDate(dateIso: String): Boolean =
        dateIso in startDateIso..endDateIso

    fun formattedDateSpan(): String {
        val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
        val shortFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
        val start = runCatching { LocalDate.parse(startDateIso) }.getOrNull() ?: return startDateIso
        if (!isRange) return start.format(formatter)
        val end = runCatching { LocalDate.parse(endDateIso) }.getOrNull() ?: return "$startDateIso – $endDateIso"
        return if (start.year == end.year) {
            "${start.format(shortFormatter)} – ${end.format(formatter)}"
        } else {
            "${start.format(formatter)} – ${end.format(formatter)}"
        }
    }
}
