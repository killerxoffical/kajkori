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
 * and uploads to Cloudinary Free tier unsigned preset. No credit card or Telegram bot needed.
 */
class CloudinaryImageUploader : ImageUploader {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override suspend fun uploadProofImage(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cloudName = BuildConfig.CLOUDINARY_CLOUD_NAME
                val preset = BuildConfig.CLOUDINARY_UPLOAD_PRESET
                require(cloudName.isNotBlank() && !cloudName.startsWith("YOUR_")) {
                    "Cloudinary cloud name not configured yet."
                }

                val compressedBytes = compressUriToJpeg(context, uri)
                val body = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("upload_preset", preset)
                    .addFormDataPart("folder", "kajkori_proofs")
                    .addFormDataPart(
                        "file",
                        "proof_${System.currentTimeMillis()}.jpg",
                        compressedBytes.toRequestBody("image/jpeg".toMediaType())
                    )
                    .build()

                val request = Request.Builder()
                    .url("https://api.cloudinary.com/v1_1/$cloudName/image/upload")
                    .post(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        throw IllegalStateException("Upload failed (${response.code})")
                    }
                    JSONObject(raw).getString("secure_url")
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
