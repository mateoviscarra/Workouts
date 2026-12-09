package com.mateoviscarra.doitall.calendar

import android.accounts.Account
import android.accounts.AccountManager
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.json.GoogleJsonResponseException
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.calendar.Calendar
import com.google.api.services.calendar.CalendarScopes
import com.google.api.services.calendar.model.Event
import com.google.api.services.calendar.model.EventDateTime
import com.google.api.services.calendar.model.EventReminder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

private const val TAG = "CalendarManager"

const val CALENDAR_SCOPES = CalendarScopes.CALENDAR_EVENTS
const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"

class RecoverableCalendarAuthException(
    val recoveryIntent: Intent?,
    message: String
) : Exception(message)

data class CalendarAuthState(
    val isConnected: Boolean,
    val email: String? = null,
    val displayName: String? = null
)

data class CalendarInfo(
    val id: String,
    val summary: String,
    val description: String?,
    val backgroundColor: String?,
    val foregroundColor: String?
)

class CalendarManager(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "calendar_prefs",
        Context.MODE_PRIVATE
    )

    private var googleSignInClient: GoogleSignInClient? = null
    private var cachedAccount: GoogleSignInAccount? = null
    private var cachedService: Calendar? = null

    companion object {
        private const val KEY_SELECTED_CALENDAR = "selected_calendar_id"
    }

    var lastAuthError: String? = null
        private set
    var hasAuthError: Boolean = false
        private set

    fun setAuthSuccess() {
        hasAuthError = false
        lastAuthError = null
    }

    fun setAuthFailure(error: String) {
        hasAuthError = true
        lastAuthError = error
    }

    fun getGoogleSignInClient(): GoogleSignInClient {
        googleSignInClient?.let { return it }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(CALENDAR_SCOPES), Scope(DRIVE_FILE_SCOPE))
            .build()

        googleSignInClient = GoogleSignIn.getClient(context, gso)
        return googleSignInClient!!
    }

    fun getGoogleSignInClient(activity: Activity): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(CALENDAR_SCOPES), Scope(DRIVE_FILE_SCOPE))
            .build()

        return GoogleSignIn.getClient(activity, gso)
    }

    fun getAuthState(): CalendarAuthState {
        val account = getLastSignedInAccount()
        val hasPermissions = account != null && GoogleSignIn.hasPermissions(account, Scope(CALENDAR_SCOPES))
        val isConnected = account != null && account.account != null && hasPermissions && !hasAuthError
        Log.d(TAG, "getAuthState: account = ${account?.email}, hasPermissions = $hasPermissions, hasAuthError = $hasAuthError, isConnected = $isConnected")
        return CalendarAuthState(
            isConnected = isConnected,
            email = account?.email,
            displayName = account?.displayName
        )
    }

    fun getLastSignedInAccount(): GoogleSignInAccount? {
        // Always get fresh account from GoogleSignIn, don't use cache
        // cachedAccount is only used for initial state check
        val account = GoogleSignIn.getLastSignedInAccount(context)
        cachedAccount = account
        return account
    }

    fun invalidateAccountCache() {
        cachedAccount = null
        cachedService = null
    }

    fun isConnected(): Boolean {
        return getAuthState().isConnected
    }

    suspend fun disconnect() = withContext(Dispatchers.Main) {
        val client = getGoogleSignInClient()
        try {
            client.signOut().await()
        } catch (e: Exception) {
            Log.w(TAG, "signOut error", e)
        }
        cachedAccount = null
        cachedService = null
        hasAuthError = false
        lastAuthError = null
        prefs.edit().clear().apply()
    }

    fun getSelectedCalendarId(): String {
        return prefs.getString(KEY_SELECTED_CALENDAR, "primary")?.trim()?.ifBlank { "primary" } ?: "primary"
    }

    fun setSelectedCalendarId(calendarId: String) {
        val clean = calendarId.trim().ifBlank { "primary" }
        prefs.edit().putString(KEY_SELECTED_CALENDAR, clean).apply()
    }

    @Suppress("DEPRECATION")
    private fun requestAuthToken(): String? {
        val account = getLastSignedInAccount() ?: run {
            Log.e(TAG, "requestAuthToken: no account")
            setAuthFailure("Not signed in")
            return null
        }
        val email = account.email ?: run {
            Log.e(TAG, "requestAuthToken: no email")
            setAuthFailure("No account email")
            return null
        }

        val googleAccount = account.account ?: Account(email, "com.google")
        val scopeString = "oauth2:$CALENDAR_SCOPES"
        Log.d(TAG, "requestAuthToken for: $email")

        return try {
            val token = GoogleAuthUtil.getToken(context, googleAccount, scopeString)
            setAuthSuccess()
            token
        } catch (e: UserRecoverableAuthException) {
            Log.w(TAG, "requestAuthToken: user recoverable auth required", e)
            setAuthFailure("Google Calendar authorization required. Please reconnect in Calendar Settings.")
            throw RecoverableCalendarAuthException(e.intent, "Google Calendar consent required.")
        } catch (e: Exception) {
            Log.w(TAG, "GoogleAuthUtil.getToken failed, trying AccountManager fallback", e)
            try {
                val accountManager = AccountManager.get(context)
                val bundle = accountManager.getAuthToken(
                    googleAccount,
                    scopeString,
                    false,
                    null,
                    null
                ).result
                val recoveryIntent = bundle?.getParcelable<Intent>(AccountManager.KEY_INTENT)
                if (recoveryIntent != null) {
                    setAuthFailure("Google Calendar consent required. Please reconnect in Calendar Settings.")
                    throw RecoverableCalendarAuthException(recoveryIntent, "Google Calendar consent required.")
                }
                val token = bundle?.getString(AccountManager.KEY_AUTHTOKEN)
                if (token != null) {
                    setAuthSuccess()
                } else {
                    setAuthFailure("Unable to retrieve Google Calendar token. Please reconnect in Settings.")
                }
                token
            } catch (rec: RecoverableCalendarAuthException) {
                throw rec
            } catch (amEx: Exception) {
                Log.e(TAG, "requestAuthToken failed", amEx)
                setAuthFailure("Authentication error: ${amEx.localizedMessage ?: "Token request rejected"}. Please reconnect in Settings.")
                null
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun clearOAuthToken(token: String) {
        runCatching { GoogleAuthUtil.clearToken(context, token) }
        runCatching { AccountManager.get(context).invalidateAuthToken("com.google", token) }
    }

    private fun buildCalendarService(authToken: String): Calendar {
        val transport = NetHttpTransport()
        val jsonFactory = GsonFactory.getDefaultInstance()
        val credential = com.google.api.client.http.HttpRequestInitializer { request ->
            request.headers.setAuthorization("Bearer $authToken")
        }
        return Calendar.Builder(transport, jsonFactory, credential)
            .setApplicationName("Workouts")
            .build()
    }

    private suspend fun <T> executeWithTokenRetry(block: (Calendar) -> T): T = withContext(Dispatchers.IO) {
        invalidateAccountCache()
        val firstToken = requestAuthToken()
            ?: throw IllegalStateException(lastAuthError ?: "Google Calendar authorization required. Please reconnect in Settings.")
        try {
            val service = buildCalendarService(firstToken)
            cachedService = service
            block(service)
        } catch (e: GoogleJsonResponseException) {
            if (e.statusCode == 401) {
                Log.w(TAG, "401 Unauthorized from Calendar API; clearing token and retrying once")
                clearOAuthToken(firstToken)
                val freshToken = requestAuthToken()
                    ?: throw IllegalStateException(lastAuthError ?: "Google Calendar session expired. Please reconnect in Settings.")
                val retryService = buildCalendarService(freshToken)
                cachedService = retryService
                block(retryService)
            } else {
                throw e
            }
        }
    }

    fun invalidateServiceCache() {
        cachedService = null
        cachedAccount = null
    }

    suspend fun getAvailableCalendars(): Result<List<CalendarInfo>> = withContext(Dispatchers.IO) {
        try {
            val calendars = executeWithTokenRetry { service ->
                val calendarList = service.calendarList().list()
                    .setMaxResults(100)
                    .setShowHidden(false)
                    .execute()

                calendarList.items?.map { entry ->
                    CalendarInfo(
                        id = entry.id ?: "",
                        summary = entry.summary ?: "Unknown",
                        description = entry.description,
                        backgroundColor = entry.backgroundColor,
                        foregroundColor = entry.foregroundColor
                    )
                } ?: emptyList()
            }
            Result.success(calendars)
        } catch (e: Exception) {
            Log.e(TAG, "getAvailableCalendars failed", e)
            invalidateServiceCache()
            Result.failure(e)
        }
    }

    suspend fun createWorkoutEvent(
        title: String,
        date: LocalDate,
        startHour: Int = 9,
        startMinute: Int = 0,
        durationMinutes: Int = 60,
        description: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val calendarId = getSelectedCalendarId()
            val startDateTime = LocalDateTime.of(date.year, date.monthValue, date.dayOfMonth, startHour, startMinute)
            val endDateTime = startDateTime.plusMinutes(durationMinutes.toLong())
            val zoneId = ZoneId.systemDefault()

            val event = Event()
                .setSummary(title)
                .setDescription(description ?: "Workout scheduled from Workouts")

            event.start = EventDateTime()
                .setDateTime(com.google.api.client.util.DateTime(startDateTime.atZone(zoneId).toInstant().toString()))
                .setTimeZone(zoneId.id)

            event.end = EventDateTime()
                .setDateTime(com.google.api.client.util.DateTime(endDateTime.atZone(zoneId).toInstant().toString()))
                .setTimeZone(zoneId.id)

            val reminders = EventReminder()
                .setMethod("popup")
                .setMinutes(30)
            event.reminders = Event.Reminders()
                .setUseDefault(false)
                .setOverrides(listOf(reminders))

            val createdEvent = executeWithTokenRetry { service ->
                service.events().insert(calendarId, event).execute()
            }
            Result.success(createdEvent.id ?: "")
        } catch (e: GoogleJsonResponseException) {
            Log.e(TAG, "createWorkoutEvent Google API error: ${e.statusCode} ${e.details?.message}", e)
            invalidateServiceCache()
            val friendlyMsg = when (e.statusCode) {
                404 -> "Calendar ID '${getSelectedCalendarId()}' was not found. Check Calendar Settings (use 'primary' or your full ...@group.calendar.google.com ID)."
                401, 403 -> "Google Calendar permission expired or denied (${e.statusCode}). Please reconnect in Calendar Settings."
                else -> e.details?.message ?: e.localizedMessage ?: "Google Calendar error (${e.statusCode})"
            }
            Result.failure(Exception(friendlyMsg, e))
        } catch (e: Exception) {
            Log.e(TAG, "createWorkoutEvent failed", e)
            invalidateServiceCache()
            Result.failure(e)
        }
    }

    suspend fun testCalendarAccess(): Result<String> = withContext(Dispatchers.IO) {
        val calendarId = getSelectedCalendarId()
        try {
            executeWithTokenRetry { service ->
                service.events().list(calendarId)
                    .setMaxResults(1)
                    .execute()
            }
            Result.success("Connected & verified calendar '$calendarId'!")
        } catch (e: GoogleJsonResponseException) {
            invalidateServiceCache()
            val friendlyMsg = when (e.statusCode) {
                404 -> "Calendar ID '$calendarId' was not found. Use 'primary' or your full ...@group.calendar.google.com ID."
                401, 403 -> "Google Calendar permission expired or denied (${e.statusCode}). Please reconnect."
                else -> e.details?.message ?: e.localizedMessage ?: "Google Calendar error (${e.statusCode})"
            }
            Result.failure(Exception(friendlyMsg, e))
        } catch (e: Exception) {
            invalidateServiceCache()
            Result.failure(e)
        }
    }

    suspend fun getUpcomingWorkouts(maxResults: Int = 10): Result<List<Event>> = withContext(Dispatchers.IO) {
        try {
            val now = com.google.api.client.util.DateTime(System.currentTimeMillis())
            val items = executeWithTokenRetry { service ->
                service.events().list("primary")
                    .setMaxResults(maxResults)
                    .setTimeMin(now)
                    .setQ("Workout")
                    .setOrderBy("startTime")
                    .setSingleEvents(true)
                    .execute()
                    .items ?: emptyList()
            }
            Result.success(items)
        } catch (e: Exception) {
            invalidateServiceCache()
            Result.failure(e)
        }
    }
}