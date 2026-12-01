package com.example.template.presentation.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.data.DataRepository
// @datastore
import com.example.template.data.SettingsStore
// @end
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
class MainViewModel @Inject constructor(dataRepository: DataRepository) : ViewModel() {
// @end
// @datastore
class MainViewModel @Inject constructor(
  dataRepository: DataRepository,
  settingsStore: SettingsStore,
) : ViewModel() {
// @end
// @end
// @!hilt
class MainViewModel(dataRepository: DataRepository) : ViewModel() {
// @end
  val uiState: StateFlow<MainScreenUiState> =
    dataRepository.data
      .map<List<String>, MainScreenUiState>(MainScreenUiState::Success)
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
