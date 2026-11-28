package com.example.template.ui.main

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.template.R
import com.example.template.data.DefaultDataRepository
import com.example.template.databinding.FragmentMainBinding
import kotlinx.coroutines.launch

class MainFragment : Fragment(R.layout.fragment_main) {
  private val viewModel: MainScreenViewModel by viewModels {
    viewModelFactory { initializer { MainScreenViewModel(DefaultDataRepository()) } }
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    val binding = FragmentMainBinding.bind(view)

    viewLifecycleOwner.lifecycleScope.launch {
      viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.uiState.collect { binding.render(it) }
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
