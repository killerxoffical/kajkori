package com.kajkori.app.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.TimeUnit

data class UpdateDownloadProgress(
    val percent: Int = 0,
    val downloadedLabel: String = "0.0 / 0.0 MB",
    val speedLabel: String = "Connecting...",
    val isDone: Boolean = false,
    val error: String? = null
)

/**
 * Real in-app APK downloader with live byte progress and automatic Android installer launch.
 * Works seamlessly with Cloudflare R2 direct links or GitHub Releases direct APK links.
 */
object InAppUpdater {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        versionName: String,
        onProgress: (UpdateDownloadProgress) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            val cacheDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(cacheDir, "KajKori-v$versionName.apk")

            val request = Request.Builder().url(apkUrl).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Download failed (HTTP ${response.code})")
                }
                val body = response.body ?: throw IllegalStateException("Empty download response.")
                val totalBytes = body.contentLength()
                val input = body.byteStream()
                val output = FileOutputStream(apkFile)

                val buffer = ByteArray(16 * 1024)
                var downloadedBytes = 0L
                var read: Int
                val startTime = System.currentTimeMillis()
                var lastEmit = 0L

                input.use { inStream ->
                    output.use { outStream ->
                        while (inStream.read(buffer).also { read = it } != -1) {
                            outStream.write(buffer, 0, read)
                            downloadedBytes += read

                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 120L) {
                                lastEmit = now
                                val elapsedSec = ((now - startTime) / 1000.0).coerceAtLeast(0.1)
                                val speedMb = (downloadedBytes / (1024.0 * 1024.0)) / elapsedSec
                                val dlMb = downloadedBytes / (1024.0 * 1024.0)
                                val totMb = if (totalBytes > 0) totalBytes / (1024.0 * 1024.0) else dlMb
                                val pct = if (totalBytes > 0) {
                                    ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 99)
                                } else 50
                                val etaSec = if (totalBytes > 0 && speedMb > 0.01) {
                                    ((totMb - dlMb) / speedMb).toInt().coerceAtLeast(1)
                                } else 0

                                withContext(Dispatchers.Main) {
                                    onProgress(
                                        UpdateDownloadProgress(
                                            percent = pct,
                                            downloadedLabel = String.format(Locale.US, "%.1f / %.1f MB", dlMb, totMb),
                                            speedLabel = if (etaSec > 0) {
                                                String.format(Locale.US, "%.1f MB/s · ~%ds left", speedMb, etaSec)
                                            } else {
                                                String.format(Locale.US, "%.1f MB/s", speedMb)
                                            }
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                val finalMb = apkFile.length() / (1024.0 * 1024.0)
                withContext(Dispatchers.Main) {
                    onProgress(
                        UpdateDownloadProgress(
                            percent = 100,
                            downloadedLabel = String.format(Locale.US, "%.1f / %.1f MB", finalMb, finalMb),
                            speedLabel = "Download complete",
                            isDone = true
                        )
                    )
                    launchApkInstaller(context, apkFile)
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onProgress(
                    UpdateDownloadProgress(
                        error = e.message ?: "Failed to download update."
                    )
                )
            }
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(permIntent) }
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(installIntent) }
    }
}
