package com.example.template.domain.usecase

import com.example.template.domain.model.Item
import com.example.template.domain.repository.ItemRepository
// @hilt
import javax.inject.Inject
// @end
import kotlinx.coroutines.flow.Flow

// @hilt
class GetItemsUseCase @Inject constructor(private val repository: ItemRepository) {
// @end
// @!hilt
class GetItemsUseCase(private val repository: ItemRepository) {
// @end
  operator fun invoke(): Flow<List<Item>> = repository.items
}
