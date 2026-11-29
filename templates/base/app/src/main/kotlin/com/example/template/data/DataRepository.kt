package com.example.template.data

// @room
import com.example.template.data.local.ItemDao
import com.example.template.data.local.ItemEntity
// @end
// @retrofit
import com.example.template.data.remote.ItemApi
// @end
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
import kotlinx.coroutines.flow.onStart
// @end

interface DataRepository {
  val data: Flow<List<String>>
}

// @!room
// @!retrofit
// @hilt
class DefaultDataRepository @Inject constructor() : DataRepository {
// @end
// @!hilt
class DefaultDataRepository : DataRepository {
// @end
  override val data: Flow<List<String>> = flowOf(listOf("Android"))
}
// @end
// @end
// @room
// @!retrofit
class DefaultDataRepository @Inject constructor(private val itemDao: ItemDao) : DataRepository {
  override val data: Flow<List<String>> = itemDao.observeTitles().onStart {
    if (itemDao.count() == 0) itemDao.upsertAll(listOf(ItemEntity(1, "Android")))
  }
}
// @end
// @retrofit
class DefaultDataRepository @Inject constructor(
  private val itemDao: ItemDao,
  private val itemApi: ItemApi,
) : DataRepository {
  override val data: Flow<List<String>> = itemDao.observeTitles().onStart {
    runCatching { itemDao.upsertAll(itemApi.items().map { ItemEntity(it.id, it.title) }) }.onFailure { error ->
      if (error is CancellationException) throw error
      if (itemDao.count() == 0) itemDao.upsertAll(listOf(ItemEntity(1, "Android")))
    }
  }
}
// @end
// @end
// @retrofit
// @!room
class DefaultDataRepository @Inject constructor(private val itemApi: ItemApi) : DataRepository {
  override val data: Flow<List<String>> = flow { emit(itemApi.items().map { it.title }) }
}
// @end
// @end
