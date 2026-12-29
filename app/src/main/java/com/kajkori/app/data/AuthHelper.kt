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
     * When [onlyAuthorized] is true, it attempts silent auto-login for previously authorized
     * accounts (including after clearing app data if the Google account remains on the phone).
     */
    suspend fun requestGoogleAccount(
        context: Context,
        onlyAuthorized: Boolean
    ): Result<GoogleIdTokenCredential> {
        return runCatching {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(onlyAuthorized)
                .setAutoSelectEnabled(onlyAuthorized)
                .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                GoogleIdTokenCredential.createFrom(credential.data)
            } else {
                throw IllegalStateException("Unexpected credential type received.")
            }
        }.recoverCatching { throwable ->
            if (throwable is GetCredentialCancellationException) {
                throw IllegalStateException("Google Sign-In was cancelled.")
            }
            if (throwable is NoCredentialException) {
                throw IllegalStateException("No matching Google account found on this device.")
            }
            throw throwable
        }
    }
}
