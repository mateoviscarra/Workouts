package com.mateoviscarra.doitall.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.mateoviscarra.doitall.MainActivity
import com.mateoviscarra.doitall.R
import com.mateoviscarra.doitall.data.NutritionRepository
import com.mateoviscarra.doitall.data.SupplementPill
import com.mateoviscarra.doitall.data.TimeFormatPreference
import com.mateoviscarra.doitall.data.persist.WeightUnit
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class HealthWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE_PILL -> {
                val pillId = intent.getStringExtra(EXTRA_PILL_ID) ?: return
                val repo = NutritionRepository(context.applicationContext)
                val todayIso = LocalDate.now().toString()
                val pill = repo.supplements.value.firstOrNull { it.id == pillId } ?: return
                // togglePillTaken -> savePillLogsToDisk already calls refreshAll(context) synchronously
                repo.togglePillTaken(pill, todayIso)
            }

            ACTION_STEP_WEIGHT -> {
                val delta = intent.getFloatExtra(EXTRA_WEIGHT_DELTA, 0f)
                if (delta == 0f) return
                val repo = NutritionRepository(context.applicationContext)
                val todayIso = LocalDate.now().toString()
                val baseEntry = repo.weightLogs.value.firstOrNull { it.dateIso == todayIso }
                    ?: repo.weightLogs.value.firstOrNull()
                val baseWeight = baseEntry?.weight ?: 70.0f
                val unit = baseEntry?.unit ?: WeightUnit.KG
                val nextWeight = (((baseWeight + delta) * 10f).roundToInt() / 10f).coerceAtLeast(1f)
                // logWeight -> saveWeightLogsToDisk already calls refreshAll(context) synchronously
                repo.logWeight(
                    dateIso = todayIso,
                    weight = nextWeight,
                    unit = unit,
                    note = baseEntry?.takeIf { it.dateIso == todayIso }?.note.orEmpty()
                )
            }

            ACTION_REFRESH -> refreshAll(context)
        }
    }

    companion object {
        const val ACTION_TOGGLE_PILL = "com.mateoviscarra.doitall.widget.ACTION_TOGGLE_PILL"
        const val ACTION_STEP_WEIGHT = "com.mateoviscarra.doitall.widget.ACTION_STEP_WEIGHT"
        const val ACTION_REFRESH = "com.mateoviscarra.doitall.widget.ACTION_REFRESH"
        const val EXTRA_PILL_ID = "extra_pill_id"
        const val EXTRA_WEIGHT_DELTA = "extra_weight_delta"

        fun formatWeight(weight: Float): String {
            val rounded2 = (weight * 100f).roundToInt()
            return if (rounded2 % 10 == 0) {
                String.format(Locale.US, "%.1f", weight)
            } else {
                String.format(Locale.US, "%.2f", weight)
            }
        }

        fun refreshAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val component = ComponentName(appContext, HealthWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return

            updateWidgets(appContext, manager, ids)
        }

        private fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val appContext = context.applicationContext
            val repo = NutritionRepository(appContext)
            val today = LocalDate.now()
            val todayIso = today.toString()
            val use24Hour = TimeFormatPreference.is24Hour(appContext)

            val allWeights = repo.weightLogs.value
            val todayWeight = allWeights.firstOrNull { it.dateIso == todayIso }
            val latestWeight = allWeights.firstOrNull()

            val scheduledPills = repo.supplements.value
                .filter { it.isScheduledForDate(today) }
                .sortedWith(
                    compareBy<SupplementPill>(
                        { it.reminderTimes.minOrNull() ?: "99:99" },
                        { it.name.lowercase() }
                    )
                )
            val logsByPillId = repo.pillLogs.value
                .filter { it.dateIso == todayIso }
                .associateBy { it.pillId }
            val takenCount = scheduledPills.count { it.id in logsByPillId }
            val totalCount = scheduledPills.size

            val dateLabel = today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(appContext.packageName, R.layout.widget_health)

                views.setTextViewText(R.id.widget_date, "Today • $dateLabel")
                views.setTextViewText(R.id.widget_pills_summary, "$takenCount/$totalCount pills")

                val allPillsTaken = totalCount > 0 && takenCount == totalCount
                views.setInt(
                    R.id.widget_pills_summary,
                    "setBackgroundResource",
                    if (allPillsTaken) R.drawable.widget_badge_taken else R.drawable.widget_badge_pending
                )
                views.setTextColor(
                    R.id.widget_pills_summary,
                    appContext.getColor(
                        if (allPillsTaken) R.color.widget_on_emerald_bg else R.color.widget_on_primary_container
                    )
                )

                val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                val openAppPi = PendingIntent.getActivity(
                    appContext,
                    appWidgetId * 10 + 1,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_header, openAppPi)

                val displayEntry = todayWeight ?: latestWeight
                if (displayEntry != null) {
                    val unitLabel = if (displayEntry.unit == WeightUnit.LBS) "lb" else "kg"
                    views.setTextViewText(
                        R.id.widget_weight_value,
                        "${formatWeight(displayEntry.weight)} $unitLabel"
                    )
                    if (todayWeight != null) {
                        views.setTextViewText(R.id.widget_weight_subtitle, "Logged today")
                        views.setTextColor(
                            R.id.widget_weight_subtitle,
                            appContext.getColor(R.color.widget_emerald)
                        )
                        views.setTextViewText(R.id.widget_weight_log_btn, "Edit")
                    } else {
                        val lastDate = runCatching {
                            LocalDate.parse(displayEntry.dateIso)
                                .format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))
                        }.getOrDefault(displayEntry.dateIso)
                        views.setTextViewText(R.id.widget_weight_subtitle, "Last: $lastDate")
                        views.setTextColor(
                            R.id.widget_weight_subtitle,
                            appContext.getColor(R.color.widget_text_secondary)
                        )
                        views.setTextViewText(R.id.widget_weight_log_btn, "Log")
                    }
                } else {
                    views.setTextViewText(R.id.widget_weight_value, "— kg")
                    views.setTextViewText(R.id.widget_weight_subtitle, "Tap to log weight")
                    views.setTextColor(
                        R.id.widget_weight_subtitle,
                        appContext.getColor(R.color.widget_text_secondary)
                    )
                    views.setTextViewText(R.id.widget_weight_log_btn, "Log")
                }

                val quickWeightIntent = Intent(appContext, QuickWeightDialogActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val quickWeightPi = PendingIntent.getActivity(
                    appContext,
                    appWidgetId * 10 + 2,
                    quickWeightIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_weight_info, quickWeightPi)
                views.setOnClickPendingIntent(R.id.widget_weight_log_btn, quickWeightPi)

                views.setOnClickPendingIntent(
                    R.id.widget_weight_minus,
                    buildStepWeightPendingIntent(appContext, appWidgetId * 10 + 3, -0.1f)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_weight_plus,
                    buildStepWeightPendingIntent(appContext, appWidgetId * 10 + 4, +0.1f)
                )

                // Populate pill rows atomically in a single updateAppWidget call
                views.removeAllViews(R.id.widget_pills_container)
                if (scheduledPills.isEmpty()) {
                    views.setViewVisibility(R.id.widget_pills_container, View.GONE)
                    views.setViewVisibility(R.id.widget_pills_empty, View.VISIBLE)
                    views.setOnClickPendingIntent(R.id.widget_pills_empty, openAppPi)
                } else {
                    views.setViewVisibility(R.id.widget_pills_container, View.VISIBLE)
                    views.setViewVisibility(R.id.widget_pills_empty, View.GONE)

                    scheduledPills.forEachIndexed { idx, pill ->
                        val takenLog = logsByPillId[pill.id]
                        val isTaken = takenLog != null
                        val rowViews = RemoteViews(appContext.packageName, R.layout.widget_pill_item)

                        rowViews.setTextViewText(R.id.widget_pill_name, pill.name)
                        val timePart = if (isTaken && takenLog != null) {
                            val formatted = TimeFormatPreference.formatTime(takenLog.takenTime, use24Hour)
                            if (formatted.isNotBlank()) "Taken at $formatted" else "Taken"
                        } else {
                            val nextTime = pill.reminderTimes.firstOrNull()
                            if (nextTime != null) "Scheduled ${TimeFormatPreference.formatTime(nextTime, use24Hour)}" else "Scheduled today"
                        }
                        val subtitle = if (pill.dosageDescription.isNotBlank()) {
                            "${pill.dosageDescription} • $timePart"
                        } else {
                            timePart
                        }
                        rowViews.setTextViewText(R.id.widget_pill_subtitle, subtitle)

                        if (isTaken) {
                            rowViews.setImageViewResource(R.id.widget_pill_circle, R.drawable.widget_check_circle_done)
                            rowViews.setViewVisibility(R.id.widget_pill_check_icon, View.VISIBLE)
                            rowViews.setTextViewText(R.id.widget_pill_action, "Taken")
                            rowViews.setInt(R.id.widget_pill_action, "setBackgroundResource", R.drawable.widget_badge_taken)
                            rowViews.setTextColor(
                                R.id.widget_pill_action,
                                appContext.getColor(R.color.widget_on_emerald_bg)
                            )
                        } else {
                            rowViews.setImageViewResource(R.id.widget_pill_circle, R.drawable.widget_check_circle_pending)
                            rowViews.setViewVisibility(R.id.widget_pill_check_icon, View.GONE)
                            rowViews.setTextViewText(R.id.widget_pill_action, "Take")
                            rowViews.setInt(R.id.widget_pill_action, "setBackgroundResource", R.drawable.widget_badge_pending)
                            rowViews.setTextColor(
                                R.id.widget_pill_action,
                                appContext.getColor(R.color.widget_on_primary_container)
                            )
                        }

                        val toggleIntent = Intent(appContext, HealthWidgetProvider::class.java).apply {
                            action = ACTION_TOGGLE_PILL
                            putExtra(EXTRA_PILL_ID, pill.id)
                        }
                        val reqCode = abs(appWidgetId * 1000 + idx + pill.id.hashCode())
                        val togglePi = PendingIntent.getBroadcast(
                            appContext,
                            reqCode,
                            toggleIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        rowViews.setOnClickPendingIntent(R.id.widget_pill_row, togglePi)
                        views.addView(R.id.widget_pills_container, rowViews)
                    }
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun buildStepWeightPendingIntent(
            context: Context,
            requestCode: Int,
            delta: Float
        ): PendingIntent {
            val intent = Intent(context, HealthWidgetProvider::class.java).apply {
                action = ACTION_STEP_WEIGHT
                putExtra(EXTRA_WEIGHT_DELTA, delta)
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
