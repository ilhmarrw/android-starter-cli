package com.example.template.domain.repository

import com.example.template.domain.model.Item
import kotlinx.coroutines.flow.Flow

interface ItemRepository {
  val items: Flow<List<Item>>
}
