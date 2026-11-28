package com.example.template.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.template.R
import com.example.template.data.DefaultDataRepository
import com.example.template.ui.theme.AppTheme

@Composable
fun MainScreen(
  viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(DefaultDataRepository()) },
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  MainContent(uiState)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainContent(uiState: MainScreenUiState) {
  Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }) { padding ->
    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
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

@Preview(showBackground = true)
@Composable
private fun MainContentPreview() {
  AppTheme { MainContent(MainScreenUiState.Success(listOf("Android"))) }
}
