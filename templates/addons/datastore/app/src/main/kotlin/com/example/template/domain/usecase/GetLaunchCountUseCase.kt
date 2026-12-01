package com.example.template.domain.usecase

import com.example.template.domain.repository.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetLaunchCountUseCase @Inject constructor(private val repository: SettingsRepository) {
  operator fun invoke(): Flow<Int> = repository.launchCount
}
