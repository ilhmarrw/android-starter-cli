package com.example.template.domain.usecase

import com.example.template.domain.repository.SettingsRepository
import javax.inject.Inject

class IncrementLaunchCountUseCase @Inject constructor(private val repository: SettingsRepository) {
  suspend operator fun invoke() = repository.incrementLaunchCount()
}
