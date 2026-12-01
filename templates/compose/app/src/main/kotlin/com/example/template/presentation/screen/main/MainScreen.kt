package com.example.template.presentation.screen.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
// @coil
import androidx.compose.foundation.layout.aspectRatio
// @end
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
// @datastore
import androidx.compose.ui.res.pluralStringResource
// @end
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
// @hilt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
// @end
import androidx.lifecycle.compose.collectAsStateWithLifecycle
// @!hilt
import androidx.lifecycle.viewmodel.compose.viewModel
// @end
// @coil
import coil3.compose.AsyncImage
// @end
import com.example.template.R
// @!hilt
import com.example.template.data.repository.ItemRepositoryImpl
import com.example.template.domain.usecase.GetItemsUseCase
// @end
import com.example.template.presentation.theme.AppTheme

// @coil
private const val IMAGE_URL = "https://picsum.photos/seed/android/600/300"

// @end
@Composable
fun MainScreen(
  // @hilt
  viewModel: MainViewModel = hiltViewModel(),
  // @end
  // @!hilt
  viewModel: MainViewModel = viewModel { MainViewModel(GetItemsUseCase(ItemRepositoryImpl())) },
  // @end
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  // @datastore
  val launchCount by viewModel.launchCount.collectAsStateWithLifecycle()
  // @end
  MainContent(
    uiState,
    // @datastore
    launchCount,
    // @end
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainContent(
  uiState: MainScreenUiState,
  // @datastore
  launchCount: Int,
  // @end
) {
  Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }) { padding ->
    Column(Modifier.fillMaxSize().padding(padding)) {
      // @coil
      AsyncImage(
        model = IMAGE_URL,
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().aspectRatio(2f),
      )
      // @end
      // @datastore
      Text(
        text = pluralStringResource(R.plurals.launch_count, launchCount, launchCount),
        modifier = Modifier.padding(16.dp),
        style = MaterialTheme.typography.bodyLarge,
      )
      // @end
      Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        when (uiState) {
          MainScreenUiState.Loading -> CircularProgressIndicator()
          MainScreenUiState.Error -> Text(stringResource(R.string.error_loading))
          is MainScreenUiState.Success ->
            Column {
              uiState.data.forEach {
                Text(
                  text = stringResource(R.string.greeting, it),
                  modifier = Modifier.padding(16.dp),
                  style = MaterialTheme.typography.bodyLarge,
                )
              }
            }
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun MainContentPreview() {
  AppTheme {
    MainContent(
      MainScreenUiState.Success(listOf("Android")),
      // @datastore
      launchCount = 3,
      // @end
    )
  }
}
