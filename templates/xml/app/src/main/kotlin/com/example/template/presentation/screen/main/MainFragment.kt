package com.example.template.presentation.screen.main

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
// @!hilt
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
// @end
// @coil
import coil3.load
// @end
import com.example.template.R
// @!hilt
import com.example.template.data.repository.ItemRepositoryImpl
// @end
import com.example.template.databinding.FragmentMainBinding
// @!hilt
import com.example.template.domain.usecase.GetItemsUseCase
// @end
// @hilt
import dagger.hilt.android.AndroidEntryPoint
// @end
import kotlinx.coroutines.launch

// @coil
private const val IMAGE_URL = "https://picsum.photos/seed/android/600/300"

// @end
// @hilt
@AndroidEntryPoint
// @end
class MainFragment : Fragment(R.layout.fragment_main) {
  // @hilt
  private val viewModel: MainViewModel by viewModels()
  // @end
  // @!hilt
  private val viewModel: MainViewModel by viewModels {
    viewModelFactory { initializer { MainViewModel(GetItemsUseCase(ItemRepositoryImpl())) } }
  }
  // @end

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    val binding = FragmentMainBinding.bind(view)
    // @coil
    binding.image.load(IMAGE_URL)
    // @end

    viewLifecycleOwner.lifecycleScope.launch {
      viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        launch { viewModel.uiState.collect { binding.render(it) } }
        // @datastore
        launch {
          viewModel.launchCount.collect {
            binding.launchCount.text = resources.getQuantityString(R.plurals.launch_count, it, it)
          }
        }
        // @end
      }
    }
  }

  private fun FragmentMainBinding.render(state: MainScreenUiState) {
    progress.isVisible = state == MainScreenUiState.Loading
    message.isVisible = state != MainScreenUiState.Loading
    message.text =
      when (state) {
        MainScreenUiState.Loading -> null
        MainScreenUiState.Error -> getString(R.string.error_loading)
        is MainScreenUiState.Success ->
          state.data.joinToString("\n") { getString(R.string.greeting, it) }
      }
  }
}
