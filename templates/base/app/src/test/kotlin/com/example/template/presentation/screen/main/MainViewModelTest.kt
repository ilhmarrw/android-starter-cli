package com.example.template.presentation.screen.main

// @datastore
import com.example.template.data.SettingsStore
// @end
import com.example.template.domain.model.Item
import com.example.template.domain.repository.ItemRepository
import com.example.template.domain.usecase.GetItemsUseCase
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

    val state = viewModel.uiState.first { it != MainScreenUiState.Loading }

    assertEquals(MainScreenUiState.Success(listOf("Sample")), state)
  }

  @Test
  fun uiState_showsErrorWhenRepositoryFails() = runTest {
    val viewModel = viewModel(flow { error("boom") })

    val state = viewModel.uiState.first { it != MainScreenUiState.Loading }

    assertEquals(MainScreenUiState.Error, state)
  }
// @datastore

  @Test
  fun incrementsLaunchCountOnStart() = runTest {
    val viewModel = viewModel(flowOf(emptyList()))

    assertEquals(1, viewModel.launchCount.first { it > 0 })
  }
// @end

  private fun viewModel(items: Flow<List<Item>>) =
    MainViewModel(
      GetItemsUseCase(FakeItemRepository(items)),
      // @datastore
      FakeSettingsStore(),
      // @end
    )
}

private class FakeItemRepository(override val items: Flow<List<Item>>) : ItemRepository
// @datastore

private class FakeSettingsStore : SettingsStore {
  private val count = MutableStateFlow(0)
  override val launchCount: Flow<Int> = count

  override suspend fun incrementLaunchCount() {
    count.value += 1
  }
}
// @end
