package com.example.template.presentation.screen.main

import com.example.template.domain.model.Item
import com.example.template.domain.repository.ItemRepository
// @datastore
import com.example.template.domain.repository.SettingsRepository
// @end
import com.example.template.domain.usecase.GetItemsUseCase
// @datastore
import com.example.template.domain.usecase.GetLaunchCountUseCase
import com.example.template.domain.usecase.IncrementLaunchCountUseCase
// @end
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
// @datastore
import kotlinx.coroutines.flow.MutableStateFlow
// @end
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
class MainViewModelTest {
  @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

  @After fun tearDown() = Dispatchers.resetMain()

  @Test
  fun uiState_showsRepositoryData() = runTest {
    val viewModel = viewModel(flowOf(listOf(Item(1, "Sample"))))

    val state = viewModel.uiState.first { !it.isLoading }

    assertEquals(listOf(Item(1, "Sample")), state.items)
    assertEquals(false, state.hasError)
  }

  @Test
  fun uiState_showsErrorWhenRepositoryFails() = runTest {
    val viewModel = viewModel(flow { error("boom") })

    val state = viewModel.uiState.first { !it.isLoading }

    assertEquals(true, state.hasError)
  }

  @Test
  fun uiState_emptyListStopsLoading() = runTest {
    val viewModel = viewModel(flowOf(emptyList()))

    val state = viewModel.uiState.first { !it.isLoading }

    assertEquals(emptyList<Item>(), state.items)
    assertEquals(false, state.hasError)
  }
// @datastore

  @Test
  fun incrementsLaunchCountOnce() = runTest {
    val settings = FakeSettingsRepository()

    viewModel(flowOf(emptyList()), settings).uiState.first { it.launchCount > 0 }

    assertEquals(1, settings.launchCount.first())
  }

  @Test
  fun showsLaunchCountWhenRepositoryFails() = runTest {
    val state =
      viewModel(flow { error("boom") }).uiState.first { it.hasError && it.launchCount > 0 }

    assertEquals(1, state.launchCount)
  }
// @end

  // @!datastore
  private fun viewModel(items: Flow<List<Item>>) =
    MainViewModel(GetItemsUseCase(FakeItemRepository(items)))
  // @end
  // @datastore
  private fun viewModel(
    items: Flow<List<Item>>,
    settings: FakeSettingsRepository = FakeSettingsRepository(),
  ) =
    MainViewModel(
      GetItemsUseCase(FakeItemRepository(items)),
      GetLaunchCountUseCase(settings),
      IncrementLaunchCountUseCase(settings),
    )
  // @end
}

private class FakeItemRepository(override val items: Flow<List<Item>>) : ItemRepository
// @datastore

private class FakeSettingsRepository : SettingsRepository {
  private val count = MutableStateFlow(0)
  override val launchCount: Flow<Int> = count

  override suspend fun incrementLaunchCount() {
    count.value += 1
  }
}
// @end
