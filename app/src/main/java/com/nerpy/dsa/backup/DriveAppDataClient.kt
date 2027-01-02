package com.nerpy.dsa.backup

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Minimal REST v3 client for Google Drive's private appDataFolder.
 * Zero extra SDK bloat — uses standard HttpURLConnection with the AuthorizationClient Bearer token.
 */
object DriveAppDataClient {
    private const val CONNECT_TIMEOUT_MS = 12_000
    private const val READ_TIMEOUT_MS = 20_000

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    suspend fun findBackupFileId(accessToken: String): Result<String?> = withContext(Dispatchers.IO) {
        runCatching {
            val query = URLEncoder.encode(
                "name = '$BACKUP_FILE_NAME' and trashed = false",
                StandardCharsets.UTF_8.name()
            )
            val url = URL("https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&q=$query&fields=files(id,name,modifiedTime)&pageSize=5")
            val conn = openConnection(url, "GET", accessToken)
            try {
                val code = conn.responseCode
                val body = readResponseBody(conn, code)
                if (code !in 200..299) {
                    error("Drive lookup failed (HTTP $code): ${body.take(200)}")
                }
                val files = JSONObject(body).optJSONArray("files")
                if (files != null && files.length() > 0) {
                    files.getJSONObject(0).optString("id").takeIf { it.isNotBlank() }
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun downloadBackup(accessToken: String, fileId: String): Result<NerdsaBackup> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = URL("https://www.googleapis.com/drive/v3/files/$fileId?alt=media")
                val conn = openConnection(url, "GET", accessToken)
                try {
                    val code = conn.responseCode
                    val body = readResponseBody(conn, code)
                    if (code !in 200..299) {
                        error("Drive download failed (HTTP $code): ${body.take(200)}")
                    }
                    CloudBackupCodec.decode(body).getOrThrow()
                } finally {
                    conn.disconnect()
                }
            }
        }

    /**
     * Uploads or updates the single versioned JSON backup file inside appDataFolder.
     * Returns the Drive file ID.
     */
    suspend fun uploadBackup(
        accessToken: String,
        backup: NerdsaBackup,
        existingFileId: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payloadJson = CloudBackupCodec.encode(backup)
            if (!existingFileId.isNullOrBlank()) {
                val url = URL("https://www.googleapis.com/upload/drive/v3/files/$existingFileId?uploadType=media")
                val conn = openConnection(url, "PATCH", accessToken).apply {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
                try {
                    OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { writer ->
                        writer.write(payloadJson)
                    }
                    val code = conn.responseCode
                    val body = readResponseBody(conn, code)
                    if (code in 200..299) {
                        JSONObject(body).optString("id").ifBlank { existingFileId }
                    } else if (code == 404) {
                        // Cached file ID was deleted remotely — fall through to create a fresh file
                        createBackupFile(accessToken, payloadJson)
                    } else {
                        error("Drive upload failed (HTTP $code): ${body.take(200)}")
                    }
                } finally {
                    conn.disconnect()
                }
            } else {
                createBackupFile(accessToken, payloadJson)
            }
        }
    }

    private fun createBackupFile(accessToken: String, payloadJson: String): String {
        val boundary = "nerdsa_backup_${System.currentTimeMillis()}"
        val url = URL("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id")
        val metadata = JSONObject().apply {
            put("name", BACKUP_FILE_NAME)
            put("parents", org.json.JSONArray().put("appDataFolder"))
            put("mimeType", "application/json")
        }.toString()

        val multipartBody = buildString {
            append("--$boundary\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            append(metadata)
            append("\r\n--$boundary\r\n")
            append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            append(payloadJson)
            append("\r\n--$boundary--\r\n")
        }

        val conn = openConnection(url, "POST", accessToken).apply {
            doOutput = true
            setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
        }
        try {
            OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { writer ->
                writer.write(multipartBody)
            }
            val code = conn.responseCode
            val body = readResponseBody(conn, code)
            if (code !in 200..299) {
                error("Drive create failed (HTTP $code): ${body.take(200)}")
            }
            return JSONObject(body).optString("id").ifBlank {
                error("Drive create returned empty file ID.")
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun openConnection(url: URL, method: String, accessToken: String): HttpURLConnection {
        return (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $accessToken")
        }
    }

    private fun readResponseBody(conn: HttpURLConnection, statusCode: Int): String {
        val stream = if (statusCode in 200..299) conn.inputStream else conn.errorStream
        return stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() }.orEmpty()
    }
}
