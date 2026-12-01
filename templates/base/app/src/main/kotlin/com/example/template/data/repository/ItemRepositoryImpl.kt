package com.example.template.data.repository

// @room
import com.example.template.data.local.ItemDao
import com.example.template.data.local.ItemEntity
// @end
// @room,retrofit
import com.example.template.data.mapper.toDomain
// @end
// @room
// @retrofit
import com.example.template.data.mapper.toEntity
// @end
// @end
// @retrofit
import com.example.template.data.remote.ItemApi
// @end
import com.example.template.domain.model.Item
import com.example.template.domain.repository.ItemRepository
// @hilt
import javax.inject.Inject
// @end
// @room
// @retrofit
import kotlin.coroutines.cancellation.CancellationException
// @end
// @end
import kotlinx.coroutines.flow.Flow
// @!room
// @!retrofit
import kotlinx.coroutines.flow.flowOf
// @end
// @end
// @retrofit
// @!room
import kotlinx.coroutines.flow.flow
// @end
// @end
// @room
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
// @end

// @!room
// @!retrofit
// @hilt
class ItemRepositoryImpl @Inject constructor() : ItemRepository {
// @end
// @!hilt
class ItemRepositoryImpl : ItemRepository {
// @end
  override val items: Flow<List<Item>> = flowOf(listOf(Item(1, "Android")))
}
// @end
// @end
// @room
// @!retrofit
class ItemRepositoryImpl @Inject constructor(private val itemDao: ItemDao) : ItemRepository {
  override val items: Flow<List<Item>> = itemDao.observeAll()
    .onStart {
      if (itemDao.count() == 0) itemDao.upsertAll(listOf(ItemEntity(1, "Android")))
    }
    .map { list -> list.map { it.toDomain() } }
}
// @end
// @retrofit
class ItemRepositoryImpl @Inject constructor(
  private val itemDao: ItemDao,
  private val itemApi: ItemApi,
) : ItemRepository {
  override val items: Flow<List<Item>> = itemDao.observeAll()
    .onStart {
      runCatching { itemDao.upsertAll(itemApi.items().map { it.toEntity() }) }.onFailure { error ->
        if (error is CancellationException) throw error
        if (itemDao.count() == 0) itemDao.upsertAll(listOf(ItemEntity(1, "Android")))
      }
    }
    .map { list -> list.map { it.toDomain() } }
}
// @end
// @end
// @retrofit
// @!room
class ItemRepositoryImpl @Inject constructor(private val itemApi: ItemApi) : ItemRepository {
  override val items: Flow<List<Item>> = flow { emit(itemApi.items().map { it.toDomain() }) }
}
// @end
// @end
