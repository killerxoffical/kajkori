package com.kajkori.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.kajkori.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

interface ImageUploader {
    suspend fun uploadProofImage(context: Context, uri: Uri): Result<String>
}

/**
 * Compresses proof screenshots on-device (max 1080px, ~72% quality -> ~60-120 KB)
 * and uploads to Cloudflare R2 via the Kaj Kori Worker (10 GB free storage, zero egress fees).
 */
class CloudflareR2ImageUploader : ImageUploader {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override suspend fun uploadProofImage(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val uploadUrl = BuildConfig.CLOUDFLARE_UPLOAD_URL
                require(uploadUrl.startsWith("https://")) {
                    "Cloudflare upload URL is not configured."
                }

                val compressedBytes = compressUriToJpeg(context, uri)
                val body = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "file",
                        "proof_${System.currentTimeMillis()}.jpg",
                        compressedBytes.toRequestBody("image/jpeg".toMediaType())
                    )
                    .build()

                val request = Request.Builder()
                    .url(uploadUrl)
                    .post(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        throw IllegalStateException("Upload failed (HTTP ${response.code})")
                    }
                    val json = JSONObject(raw)
                    json.optString("secure_url").ifBlank { json.getString("url") }
                }
            }
        }

    private fun compressUriToJpeg(context: Context, uri: Uri): ByteArray {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Could not open selected image.")
        val original = input.use { BitmapFactory.decodeStream(it) }
            ?: throw IllegalArgumentException("Invalid image format.")

        val maxDim = 1080
        val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height).toFloat())
        val resized = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }

        val out = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 72, out)
        if (resized !== original) resized.recycle()
        original.recycle()
        return out.toByteArray()
    }
}

class LocalMockImageUploader : ImageUploader {
    override suspend fun uploadProofImage(context: Context, uri: Uri): Result<String> {
        delay(500)
        return Result.success(uri.toString())
    }
}
