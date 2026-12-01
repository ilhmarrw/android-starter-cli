package com.example.template.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
  val launchCount: Flow<Int>

  suspend fun incrementLaunchCount()
}
