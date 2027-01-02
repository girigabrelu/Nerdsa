package com.nerpy.dsa.firebase

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.GoogleAuthProvider

sealed class GoogleCredentialResult {
    data class Success(val credential: AuthCredential, val displayName: String?) : GoogleCredentialResult()
    data class Cancelled(val message: String) : GoogleCredentialResult()
    data class Failure(val message: String) : GoogleCredentialResult()
}

/**
 * Uses Android Credential Manager with the Firebase web client ID (default_web_client_id)
 * to obtain a Google ID token for FirebaseAuth.
 */
object GoogleCredentialHelper {
    private const val TAG = "NerdsaFirebaseAuth"

    fun resolveWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId == 0) return null
        return runCatching { context.getString(resId).trim().takeIf { it.isNotEmpty() } }.getOrNull()
    }

    suspend fun getGoogleCredential(activityContext: Context): GoogleCredentialResult {
        val webClientId = resolveWebClientId(activityContext)
        if (webClientId.isNullOrBlank()) {
            Log.e(TAG, "default_web_client_id resource missing in app/google-services.json")
            return GoogleCredentialResult.Failure(
                "Google Sign-In is not configured yet. Enable Google Sign-In in Firebase Console, add your SHA-1, and replace app/google-services.json."
            )
        }

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val credentialManager = CredentialManager.create(activityContext)
            val response = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val cred = response.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleId = GoogleIdTokenCredential.createFrom(cred.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleId.idToken, null)
                GoogleCredentialResult.Success(firebaseCred, googleId.displayName)
            } else {
                Log.e(TAG, "Unexpected credential type: ${cred.type}")
                GoogleCredentialResult.Failure("Unexpected Google credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.d(TAG, "Credential Manager cancelled by user: ${e.message}")
            GoogleCredentialResult.Cancelled("Google sign-in was cancelled.")
        } catch (e: NoCredentialException) {
            Log.e(TAG, "NoCredentialException: ${e.type} - ${e.message}")
            GoogleCredentialResult.Failure(
                "No Google account available for sign-in. Check device accounts and Firebase SHA-1 setup."
            )
        } catch (e: GetCredentialException) {
            Log.e(TAG, "GetCredentialException: class=${e::class.java.simpleName} type=${e.type} message=${e.message}")
            GoogleCredentialResult.Failure(e.message ?: "Google sign-in failed (${e.type}).")
        } catch (t: Throwable) {
            Log.e(TAG, "Google sign-in error: class=${t::class.java.name} message=${t.message}")
            GoogleCredentialResult.Failure(t.message ?: "Google sign-in failed.")
        }
    }
}
