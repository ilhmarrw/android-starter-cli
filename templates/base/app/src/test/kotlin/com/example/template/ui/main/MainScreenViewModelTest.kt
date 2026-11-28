package com.example.template.ui.main

import com.example.template.data.DataRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {
  @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

  @After fun tearDown() = Dispatchers.resetMain()

  @Test
  fun uiState_showsRepositoryData() = runTest {
    val viewModel = MainScreenViewModel(FakeDataRepository(flowOf(listOf("Sample"))))

    val state = viewModel.uiState.first { it != MainScreenUiState.Loading }

    assertEquals(MainScreenUiState.Success(listOf("Sample")), state)
  }

  @Test
  fun uiState_showsErrorWhenRepositoryFails() = runTest {
    val viewModel = MainScreenViewModel(FakeDataRepository(flow { error("boom") }))

    val state = viewModel.uiState.first { it != MainScreenUiState.Loading }

    assertEquals(MainScreenUiState.Error, state)
  }
}

private class FakeDataRepository(override val data: Flow<List<String>>) : DataRepository
