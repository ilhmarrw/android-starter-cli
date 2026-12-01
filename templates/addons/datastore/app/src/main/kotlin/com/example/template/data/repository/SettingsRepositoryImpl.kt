package com.example.template.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import com.example.template.domain.repository.SettingsRepository
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl @Inject constructor(private val dataStore: DataStore<Preferences>) :
  SettingsRepository {
  override val launchCount: Flow<Int> =
    dataStore.data
      .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
      .map { it[LAUNCH_COUNT] ?: 0 }

  override suspend fun incrementLaunchCount() {
    dataStore.edit { it[LAUNCH_COUNT] = (it[LAUNCH_COUNT] ?: 0) + 1 }
  }

  private companion object {
    val LAUNCH_COUNT = intPreferencesKey("launch_count")
  }
}
