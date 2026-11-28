package com.example.template

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.template.databinding.ActivityMainBinding
// @hilt
import dagger.hilt.android.AndroidEntryPoint
// @end

// @hilt
@AndroidEntryPoint
// @end
class MainActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val binding = ActivityMainBinding.inflate(layoutInflater)
    setContentView(binding.root)

    ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
      val insets =
        windowInsets.getInsets(
          WindowInsetsCompat.Type.systemBars() or
            WindowInsetsCompat.Type.displayCutout() or
            WindowInsetsCompat.Type.ime(),
        )
      view.updatePadding(insets.left, insets.top, insets.right, insets.bottom)
      // Consumed so Material components don't apply the same padding again.
      WindowInsetsCompat.CONSUMED
    }
  }
}
