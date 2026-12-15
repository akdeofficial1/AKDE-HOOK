package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.configureAppCheck
import com.example.ui.AppRoot
import com.example.ui.theme.HookFypTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before UI or ViewModels
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent {
      HookFypTheme {
        AppRoot()
      }
    }
  }
}
