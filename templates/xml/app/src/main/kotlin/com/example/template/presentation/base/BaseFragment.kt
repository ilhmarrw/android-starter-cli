package com.example.template.presentation.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import kotlinx.coroutines.launch

abstract class BaseFragment<VB : ViewBinding>(
  private val inflate: (LayoutInflater, ViewGroup?, Boolean) -> VB
) : Fragment() {
  private var _binding: VB? = null
  protected val binding: VB
    get() = checkNotNull(_binding) { "binding is only valid between onCreateView and onDestroyView" }

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?,
  ): View = inflate(inflater, container, false).also { _binding = it }.root

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    initComponents()
    subscribeListeners()
    subscribeObservers()
  }

  override fun onDestroyView() {
    _binding = null
    super.onDestroyView()
  }

  protected open fun initComponents() {}

  protected open fun subscribeListeners() {}

  protected abstract fun subscribeObservers()

  protected fun <S : Any, E : Any> BaseViewModel<S, E>.observe(
    render: (S) -> Unit,
    handleEvent: (E) -> Unit = {},
  ) {
    viewLifecycleOwner.lifecycleScope.launch {
      viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        launch { uiState.collect(render) }
        launch { events.collect(handleEvent) }
      }
    }
  }
}
