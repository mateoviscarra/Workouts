package com.mateoviscarra.cadence.data

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider

object GeminiCoachLauncher {
    private const val GEMINI_PACKAGE = "com.google.android.apps.bard"

    fun shareContextToGeminiApp(context: Context, promptText: String) {
        val appContext = context.applicationContext
        val backupManager = DataBackupManager(appContext)
        val contextFile = backupManager.writeLiveCoachContextFile()
        val fileUri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            contextFile
        )

        val trimmedPrompt = promptText.trim()
        val effectivePrompt = trimmedPrompt.ifBlank {
            "Use the attached Cadence data as context for our conversation. Ask what I'd like help with today or give a brief check-in."
        }

        if (trimmedPrompt.isNotBlank()) {
            val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("Cadence Coach Prompt", trimmedPrompt))
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            putExtra(Intent.EXTRA_SUBJECT, "Cadence Live Coach Context")
            putExtra(Intent.EXTRA_TEXT, effectivePrompt)
            setPackage(GEMINI_PACKAGE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
            if (trimmedPrompt.isNotBlank()) {
                Toast.makeText(appContext, "Opened Gemini with live context (prompt also copied)", Toast.LENGTH_SHORT).show()
            }
        } catch (_: ActivityNotFoundException) {
            val fallback = Intent(intent).apply { setPackage(null) }
            val chooser = Intent.createChooser(fallback, "Share Cadence Context to AI").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
            Toast.makeText(appContext, "Gemini app not found — choose an AI app to share with.", Toast.LENGTH_SHORT).show()
        }
    }
}
