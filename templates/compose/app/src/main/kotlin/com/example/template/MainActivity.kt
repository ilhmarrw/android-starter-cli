package com.example.template

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.template.presentation.theme.AppTheme
// @hilt
import dagger.hilt.android.AndroidEntryPoint
// @end

// @hilt
@AndroidEntryPoint
// @end
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { AppTheme { MainNavigation() } }
  }
}
