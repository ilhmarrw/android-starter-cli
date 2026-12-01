package com.example.template.presentation.screen.main

import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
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
import com.example.template.presentation.base.BaseFragment
// @hilt
import dagger.hilt.android.AndroidEntryPoint
// @end

// @coil
private const val IMAGE_URL = "https://picsum.photos/seed/android/600/300"

// @end
// @hilt
@AndroidEntryPoint
// @end
class MainFragment : BaseFragment<FragmentMainBinding>(FragmentMainBinding::inflate) {
  // @hilt
  private val viewModel: MainViewModel by viewModels()
  // @end
  // @!hilt
  private val viewModel: MainViewModel by viewModels {
    viewModelFactory { initializer { MainViewModel(GetItemsUseCase(ItemRepositoryImpl())) } }
  }
  // @end

  // @coil
  override fun initComponents() {
    binding.image.load(IMAGE_URL)
  }

  // @end
  override fun subscribeObservers() = viewModel.observe(::render)

  private fun render(state: MainUiState) = with(binding) {
    progress.isVisible = state.isLoading
    message.isVisible = !state.isLoading
    message.text =
      when {
        state.hasError -> getString(R.string.error_loading)
        else -> state.items.joinToString("\n") { getString(R.string.greeting, it.title) }
      }
    // @datastore
    launchCount.text =
      resources.getQuantityString(R.plurals.launch_count, state.launchCount, state.launchCount)
    // @end
  }
}
