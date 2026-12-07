package com.example.addgem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.addgem.presentation.settings.SettingsScreen
import com.example.addgem.ui.theme.AddgemTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AddgemTheme {
                SettingsScreen()
            }
        }
    }
}