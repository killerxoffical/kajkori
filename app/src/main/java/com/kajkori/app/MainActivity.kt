package com.kajkori.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kajkori.app.ui.KajKoriApp
import com.kajkori.app.ui.theme.KajKoriTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KajKoriTheme {
                KajKoriApp()
            }
        }
    }
}
