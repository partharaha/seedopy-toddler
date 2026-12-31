package com.tinysprout.toddlerlearn.data

import android.util.Log
import com.tinysprout.toddlerlearn.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val CONSENT_RECIPIENT_EMAIL = "end-user@seedopy.com"
const val CURRENT_CONSENT_VERSION = "1.0"

enum class ConsentEmailStatus {
    SENT,
    PENDING_BACKEND_CONFIG,
    FAILED,
}

/**
 * Sends a minimal parental consent notification (account ID & verified parent email only)
 * directly to the configured HTTPS email webhook destined for end-user@seedopy.com.
 */
object ConsentEmailClient {
    private const val TAG = "ConsentEmail"
    private const val URL_PLACEHOLDER = "CONSENT_EMAIL_API_URL_DEFAULT_VALUE"
    private const val KEY_PLACEHOLDER = "CONSENT_EMAIL_API_KEY_DEFAULT_VALUE"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000
    private const val MAX_REDIRECTS = 2

    suspend fun sendConsentNotification(
        accountId: String,
        parentEmail: String,
        consentVersion: String = CURRENT_CONSENT_VERSION,
    ): ConsentEmailStatus = withContext(Dispatchers.IO) {
        val rawUrl = BuildConfig.CONSENT_EMAIL_API_URL.trim()
        val rawKey = BuildConfig.CONSENT_EMAIL_API_KEY.trim()

        if (rawUrl.isEmpty() || rawUrl == URL_PLACEHOLDER) {
            Log.i(TAG, "Email webhook URL not configured yet; consent saved locally as pending config.")
            return@withContext ConsentEmailStatus.PENDING_BACKEND_CONFIG
        }

        val uri = runCatching { URI(rawUrl) }.getOrNull()
        val host = uri?.host?.lowercase(Locale.US).orEmpty()
        if (uri == null ||
            !uri.scheme.equals("https", ignoreCase = true) ||
            host.isBlank() ||
            host == "localhost" ||
            host == "127.0.0.1"
        ) {
            Log.w(TAG, "Consent email webhook must be a valid public HTTPS URL.")
            return@withContext ConsentEmailStatus.FAILED
        }

        val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val payload = JSONObject().apply {
            put("to", CONSENT_RECIPIENT_EMAIL)
            put("accountId", accountId)
            put("email", parentEmail)
            put("consentVersion", consentVersion)
            put("consentedAt", isoFormatter.format(Date()))
        }.toString()

        val isGoogleAppsScript = host == "script.google.com" || host == "script.googleusercontent.com"

        var connection: HttpURLConnection? = null
        try {
            connection = (uri.toURL().openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                // Google Apps Script rejects non-OAuth Authorization: Bearer headers with HTTP 401/403
                if (!isGoogleAppsScript && rawKey.isNotEmpty() && rawKey != KEY_PLACEHOLDER) {
                    setRequestProperty("Authorization", "Bearer $rawKey")
                }
            }

            connection.outputStream.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
                out.flush()
            }

            var statusCode = connection.responseCode
            var redirectCount = 0
            // Google Apps Script /exec returns HTTP 302 redirecting to script.googleusercontent.com
            while (statusCode in listOf(301, 302, 303) && redirectCount < MAX_REDIRECTS) {
                val currentConn = connection ?: break
                val location = currentConn.getHeaderField("Location").orEmpty()
                currentConn.disconnect()
                connection = null
                val redirectUri = runCatching { URI(location) }.getOrNull()
                val redirectHost = redirectUri?.host?.lowercase(Locale.US).orEmpty()
                if (redirectUri == null || !redirectUri.scheme.equals("https", ignoreCase = true) || redirectHost.isBlank()) {
                    Log.w(TAG, "Blocked invalid redirect from consent webhook.")
                    return@withContext ConsentEmailStatus.FAILED
                }
                if (redirectHost == "accounts.google.com") {
                    Log.w(TAG, "Consent webhook redirected to Google sign-in; ensure Apps Script access is set to Anyone.")
                    return@withContext ConsentEmailStatus.FAILED
                }
                val redirectConn = (redirectUri.toURL().openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                }
                connection = redirectConn
                statusCode = redirectConn.responseCode
                redirectCount++
            }

            if (statusCode in 200..299) {
                ConsentEmailStatus.SENT
            } else {
                Log.w(TAG, "Consent email webhook responded with HTTP $statusCode")
                ConsentEmailStatus.FAILED
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to send consent email notification: ${e.javaClass.simpleName}")
            ConsentEmailStatus.FAILED
        } finally {
            connection?.disconnect()
        }
    }
}
