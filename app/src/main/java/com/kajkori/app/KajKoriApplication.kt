package com.kajkori.app

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings

class KajKoriApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.USE_FIREBASE_BACKEND) {
            runCatching {
                FirebaseApp.initializeApp(this)
                // Enable disk persistence so repeated reads hit local cache instead of quota
                val settings = firestoreSettings {
                    setLocalCacheSettings(
                        PersistentCacheSettings.newBuilder()
                            .setSizeBytes(40L * 1024L * 1024L) // 40 MB local cache
                            .build()
                    )
                }
                FirebaseFirestore.getInstance().firestoreSettings = settings
            }
        }
    }
}
