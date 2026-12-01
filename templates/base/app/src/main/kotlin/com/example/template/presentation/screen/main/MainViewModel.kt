package com.example.template.presentation.screen.main

import androidx.lifecycle.viewModelScope
import com.example.template.domain.model.Item
import com.example.template.domain.usecase.GetItemsUseCase
// @datastore
import com.example.template.domain.usecase.GetLaunchCountUseCase
import com.example.template.domain.usecase.IncrementLaunchCountUseCase
// @end
import com.example.template.presentation.base.BaseViewModel
// @hilt
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
// @end
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
// @datastore
import kotlinx.coroutines.launch
// @end

data class MainUiState(
  val isLoading: Boolean = true,
  val items: List<Item> = emptyList(),
  val hasError: Boolean = false,
  // @datastore
  val launchCount: Int = 0,
  // @end
)

// @hilt
@HiltViewModel
// @!datastore
class MainViewModel @Inject constructor(getItems: GetItemsUseCase) :
  BaseViewModel<MainUiState, Nothing>(MainUiState()) {
// @end
// @datastore
class MainViewModel @Inject constructor(
  getItems: GetItemsUseCase,
  getLaunchCount: GetLaunchCountUseCase,
  incrementLaunchCount: IncrementLaunchCountUseCase,
) : BaseViewModel<MainUiState, Nothing>(MainUiState()) {
// @end
// @end
// @!hilt
class MainViewModel(getItems: GetItemsUseCase) :
  BaseViewModel<MainUiState, Nothing>(MainUiState()) {
// @end
  init {
    getItems()
      .onEach { setState { copy(isLoading = false, items = it, hasError = false) } }
      .catch { setState { copy(isLoading = false, hasError = true) } }
      .launchIn(viewModelScope)
    // @datastore
    getLaunchCount()
      .onEach { setState { copy(launchCount = it) } }
      .launchIn(viewModelScope)
    viewModelScope.launch { incrementLaunchCount() }
    // @end
  }
}
