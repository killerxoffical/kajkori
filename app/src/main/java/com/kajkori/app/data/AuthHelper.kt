package com.kajkori.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.kajkori.app.BuildConfig

object AuthHelper {
    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        val raw = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        return raw?.takeIf { it.isNotBlank() } ?: "unknown_device"
    }

    val isLiveGoogleSignInConfigured: Boolean
        get() = BuildConfig.USE_FIREBASE_BACKEND &&
            !BuildConfig.GOOGLE_WEB_CLIENT_ID.startsWith("YOUR_")

    /**
     * Launches Android Credential Manager to pick a Google account from the device.
     * When [onlyAuthorized] is true, attempts silent auto-login.
     * When [onlyAuthorized] is false and One Tap returns NoCredentialException,
     * automatically falls back to [GetSignInWithGoogleOption] (explicit Google Sign-In sheet).
     */
    suspend fun requestGoogleAccount(
        context: Context,
        onlyAuthorized: Boolean
    ): Result<GoogleIdTokenCredential> {
        val credentialManager = CredentialManager.create(context)

        suspend fun runOption(option: androidx.credentials.CredentialOption): GoogleIdTokenCredential {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val response = credentialManager.getCredential(
                request = request,
                context = context
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                return GoogleIdTokenCredential.createFrom(credential.data)
            }
            throw IllegalStateException("Unexpected credential type received.")
        }

        return runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(onlyAuthorized)
                .setAutoSelectEnabled(onlyAuthorized)
                .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                .build()
            try {
                runOption(googleIdOption)
            } catch (e: NoCredentialException) {
                if (onlyAuthorized) throw e
                // Fallback to explicit Google Sign-In button sheet (works even when One Tap has no cached credential)
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    .build()
                runOption(signInWithGoogleOption)
            }
        }.recoverCatching { throwable ->
            when (throwable) {
                is GetCredentialCancellationException ->
                    throw IllegalStateException("Google Sign-In was cancelled.")
                is NoCredentialException ->
                    throw IllegalStateException(
                        "No Google account available on this device. Please sign into Google on your phone (or verify SHA-1 in Firebase)."
                    )
                else -> throw throwable
            }
        }
    }
}
