package com.example.template.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

interface SettingsStore {
  val launchCount: Flow<Int>

  suspend fun incrementLaunchCount()
}

class DataStoreSettingsStore @Inject constructor(private val dataStore: DataStore<Preferences>) :
  SettingsStore {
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
