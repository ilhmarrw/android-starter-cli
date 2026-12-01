package com.example.template.presentation.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

abstract class BaseViewModel<S : Any, E : Any>(initialState: S) : ViewModel() {
  private val _uiState = MutableStateFlow(initialState)
  val uiState: StateFlow<S> = _uiState.asStateFlow()

  private val _events = Channel<E>(Channel.BUFFERED)
  val events: Flow<E> = _events.receiveAsFlow()

  protected fun setState(reduce: S.() -> S) = _uiState.update(reduce)

  protected fun sendEvent(event: E) {
    viewModelScope.launch { _events.send(event) }
  }
}
