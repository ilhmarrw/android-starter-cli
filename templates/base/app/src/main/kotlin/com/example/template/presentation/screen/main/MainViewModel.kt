package com.example.template.presentation.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// @datastore
import com.example.template.data.SettingsStore
// @end
import com.example.template.domain.model.Item
import com.example.template.domain.usecase.GetItemsUseCase
// @hilt
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
// @end
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
// @datastore
import kotlinx.coroutines.launch
// @end

sealed interface MainScreenUiState {
  data object Loading : MainScreenUiState

  data object Error : MainScreenUiState

  data class Success(val data: List<String>) : MainScreenUiState
}

// @hilt
@HiltViewModel
// @!datastore
class MainViewModel @Inject constructor(getItems: GetItemsUseCase) : ViewModel() {
// @end
// @datastore
class MainViewModel @Inject constructor(
  getItems: GetItemsUseCase,
  settingsStore: SettingsStore,
) : ViewModel() {
// @end
// @end
// @!hilt
class MainViewModel(getItems: GetItemsUseCase) : ViewModel() {
// @end
  val uiState: StateFlow<MainScreenUiState> =
    getItems()
      .map<List<Item>, MainScreenUiState> { items -> MainScreenUiState.Success(items.map { it.title }) }
      .catch { emit(MainScreenUiState.Error) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MainScreenUiState.Loading)
// @datastore

  val launchCount: StateFlow<Int> =
    settingsStore.launchCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

  init {
    viewModelScope.launch { settingsStore.incrementLaunchCount() }
  }
// @end
}
