package com.kajkori.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.kajkori.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AppRemoteConfig(
    val maintenanceMode: Boolean = false,
    val maintenanceTitle: String = "We'll be right back",
    val maintenanceMessage: String = "Kaj Kori is currently undergoing scheduled maintenance to improve speed, security, and payment reliability.",
    val maintenanceEta: String = "Back in ~30 minutes",
    val latestVersionCode: Int = BuildConfig.VERSION_CODE,
    val latestVersionName: String = BuildConfig.VERSION_NAME,
    val hotUpdateId: Int = BuildConfig.HOT_UPDATE_ID,
    val forceUpdate: Boolean = false,
    val apkDownloadUrl: String = BuildConfig.R2_APK_DOWNLOAD_URL,
    val releaseNotes: String = "• Improved job feed speed & UI polish\n• Added Update & Maintenance screens\n• Ready for direct Cloudflare R2 APK downloads",
    val depositBkashNumber: String = "01700000000",
    val depositNagadNumber: String = "01800000000",
    val depositRocketNumber: String = "01900000000",
    val promoBannerEnabled: Boolean = false,
    val promoBannerTitle: String = "",
    val promoBannerSubtitle: String = "",
    val promoBannerImageUrl: String = "",
    val promoBannerActionUrl: String = ""
) {
    val isUpdateAvailable: Boolean
        get() = latestVersionCode > BuildConfig.VERSION_CODE || hotUpdateId > BuildConfig.HOT_UPDATE_ID
}

class AppConfigRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    /**
     * Checks Cloudflare Worker `version.json` first (ZERO Firestore reads!),
     * falls back to GitHub raw `version.json`, and finally Firestore `app_config/remote`.
     */
    suspend fun fetchRemoteConfig(): AppRemoteConfig = withContext(Dispatchers.IO) {
        val r2Url = BuildConfig.R2_VERSION_JSON_URL
        if (r2Url.isNotBlank() && !r2Url.contains("YOUR_R2_PUBLIC_DOMAIN")) {
            val fromR2 = runCatching { fetchFromR2Json(r2Url) }.getOrNull()
            if (fromR2 != null) return@withContext fromR2
        }

        val ghUrl = BuildConfig.GITHUB_VERSION_JSON_URL
        if (ghUrl.isNotBlank()) {
            val fromGh = runCatching { fetchFromR2Json(ghUrl) }.getOrNull()
            if (fromGh != null) return@withContext fromGh
        }

        if (BuildConfig.USE_FIREBASE_BACKEND) {
            val fromFirestore = runCatching { fetchFromFirestore() }.getOrNull()
            if (fromFirestore != null) return@withContext fromFirestore
        }

        AppRemoteConfig()
    }

    private fun fetchFromR2Json(url: String): AppRemoteConfig {
        val req = Request.Builder().url(url).get().build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
            val json = JSONObject(resp.body?.string().orEmpty())
            return AppRemoteConfig(
                maintenanceMode = json.optBoolean("maintenanceMode", false),
                maintenanceTitle = json.optString("maintenanceTitle", "We'll be right back"),
                maintenanceMessage = json.optString(
                    "maintenanceMessage",
                    "Kaj Kori is currently undergoing scheduled maintenance."
                ),
                maintenanceEta = json.optString("maintenanceEta", "Back soon"),
                latestVersionCode = json.optInt("latestVersionCode", BuildConfig.VERSION_CODE),
                latestVersionName = json.optString("latestVersionName", BuildConfig.VERSION_NAME),
                hotUpdateId = json.optInt("hotUpdateId", BuildConfig.HOT_UPDATE_ID),
                forceUpdate = json.optBoolean("forceUpdate", false),
                apkDownloadUrl = json.optString("apkDownloadUrl", BuildConfig.R2_APK_DOWNLOAD_URL),
                releaseNotes = json.optString("releaseNotes", ""),
                depositBkashNumber = json.optString("depositBkashNumber", "01700000000"),
                depositNagadNumber = json.optString("depositNagadNumber", "01800000000"),
                depositRocketNumber = json.optString("depositRocketNumber", "01900000000"),
                promoBannerEnabled = json.optBoolean("promoBannerEnabled", false),
                promoBannerTitle = json.optString("promoBannerTitle", ""),
                promoBannerSubtitle = json.optString("promoBannerSubtitle", ""),
                promoBannerImageUrl = json.optString("promoBannerImageUrl", ""),
                promoBannerActionUrl = json.optString("promoBannerActionUrl", "")
            )
        }
    }

    private suspend fun fetchFromFirestore(): AppRemoteConfig? {
        val snap = FirebaseFirestore.getInstance()
            .collection("app_config")
            .document("remote")
            .get()
            .await()
        if (!snap.exists()) return null
        return AppRemoteConfig(
            maintenanceMode = snap.getBoolean("maintenanceMode") ?: false,
            maintenanceTitle = snap.getString("maintenanceTitle") ?: "We'll be right back",
            maintenanceMessage = snap.getString("maintenanceMessage")
                ?: "Kaj Kori is currently undergoing scheduled maintenance.",
            maintenanceEta = snap.getString("maintenanceEta") ?: "Back soon",
            latestVersionCode = (snap.getLong("latestVersionCode") ?: BuildConfig.VERSION_CODE.toLong()).toInt(),
            latestVersionName = snap.getString("latestVersionName") ?: BuildConfig.VERSION_NAME,
            hotUpdateId = (snap.getLong("hotUpdateId") ?: BuildConfig.HOT_UPDATE_ID.toLong()).toInt(),
            forceUpdate = snap.getBoolean("forceUpdate") ?: false,
            apkDownloadUrl = snap.getString("apkDownloadUrl") ?: BuildConfig.R2_APK_DOWNLOAD_URL,
            releaseNotes = snap.getString("releaseNotes") ?: "",
            depositBkashNumber = snap.getString("depositBkashNumber") ?: "01700000000",
            depositNagadNumber = snap.getString("depositNagadNumber") ?: "01800000000",
            depositRocketNumber = snap.getString("depositRocketNumber") ?: "01900000000",
            promoBannerEnabled = snap.getBoolean("promoBannerEnabled") ?: false,
            promoBannerTitle = snap.getString("promoBannerTitle") ?: "",
            promoBannerSubtitle = snap.getString("promoBannerSubtitle") ?: "",
            promoBannerImageUrl = snap.getString("promoBannerImageUrl") ?: "",
            promoBannerActionUrl = snap.getString("promoBannerActionUrl") ?: ""
        )
    }
}
