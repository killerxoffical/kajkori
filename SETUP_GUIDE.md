# Kaj Kori (`com.kajkori.app`) — Setup Guide

A full native **Android (Kotlin + Jetpack Compose + Material 3)** micro-job app designed for a clean **Light Theme** and **Firebase Spark (Free) tier** quota efficiency (500–1,000+ daily active users).

## 1. Connect Your Firebase Project
1. Open [Firebase Console](https://console.firebase.google.com/) → select your project (`nearning-xone-4task` or a new project).
2. Click **Add app → Android**.
3. Enter package name: **`com.kajkori.app`** (exact match!).
4. Add your app's **SHA-1** fingerprint (from Android Studio → Gradle → `signingReport` or `keytool`).
5. Download the new **`google-services.json`** and place it inside:
   `KajKori/app/google-services.json`
6. In Firebase Console → **Authentication → Sign-in method** → enable **Google** (leave Email/Password disabled).
7. Copy the **Web Client ID** shown under Google Sign-In settings and paste it into `app/build.gradle.kts`:
   ```kotlin
   buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"YOUR_WEB_CLIENT_ID.apps.googleusercontent.com\"")
   ```
8. In Firebase Console → **Firestore Database** → create database → **Rules** tab → paste the contents of [`firestore.rules`](firestore.rules) and click **Publish**.

## 2. Free Screenshot Proof Storage (Cloudinary — No Credit Card)
Because Firebase Storage requires Blaze plan, Kaj Kori uses an `ImageUploader` interface configured for **Cloudinary Free**:
1. Create a free account at [cloudinary.com](https://cloudinary.com).
2. Go to **Settings → Upload → Upload presets → Add upload preset**.
3. Set **Signing mode** to **Unsigned**, folder to `kajkori_proofs`.
4. Paste your **Cloud Name** and **Preset Name** in `app/build.gradle.kts`:
   ```kotlin
   buildConfigField("String", "CLOUDINARY_CLOUD_NAME", "\"your_cloud_name\"")
   buildConfigField("String", "CLOUDINARY_UPLOAD_PRESET", "\"your_preset_name\"")
   ```

Images are automatically resized & compressed on-device (`max 1080px, ~72% JPEG ≈ 60–120 KB`) before upload!

## 3. Quota-Saving Highlights Built In
- **Persistent Disk Cache** (`40 MB` local Firestore cache)
- **Strict Pagination** (`limit(15)`) on Job Feed
- **ViewModel Caching** (returning from Job Detail = `0` extra reads)
- **10-Second Refresh Cooldown** on the feed
- **Single-Doc Counters** (`takenCount`, `completedCount`, `maxSlots` inside each job document)
- **Single-Device Google Binding** (`device_bindings/{ANDROID_ID}`) + Auto Sign-In + **Welcome Back!** popup

## 4. Build & Run
Open `/home/antigravity/KajKori` in **Android Studio** or run from terminal:
```bash
gradle assembleDebug
```
The APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`
