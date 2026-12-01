// @room,retrofit
package com.example.template.data.repository

// @room
import com.example.template.data.local.ItemDao
import com.example.template.data.local.ItemEntity
// @end
// @retrofit
import com.example.template.data.remote.ItemApi
import com.example.template.data.remote.ItemDto
// @end
import com.example.template.domain.model.Item
// @retrofit
import java.io.IOException
// @end
// @room
import kotlinx.coroutines.flow.MutableStateFlow
// @end
import kotlinx.coroutines.flow.first
// @room
import kotlinx.coroutines.flow.map
// @end
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
// @retrofit
// @!room
import org.junit.Assert.assertTrue
// @end
// @end
import org.junit.Test

class ItemRepositoryImplTest {
  // @room
  // @!retrofit
  @Test
  fun seedsSampleRowWhenEmpty() = runTest {
    val repository = ItemRepositoryImpl(FakeItemDao())

    val items = repository.items.first { it.isNotEmpty() }

    assertEquals(listOf(Item(1, "Android")), items)
  }
  // @end
  // @end
  // @room
  // @retrofit
  @Test
  fun refreshesFromApi() = runTest {
    val dao = FakeItemDao()
    val repository = ItemRepositoryImpl(dao, FakeItemApi { listOf(ItemDto(1, "First"), ItemDto(2, "Second")) })

    repository.items.first()

    assertEquals(listOf("First", "Second"), dao.observeAll().first().map { it.title })
  }

  @Test
  fun keepsCacheWhenOffline() = runTest {
    val dao = FakeItemDao()
    dao.upsertAll(listOf(ItemEntity(1, "Cached")))
    val repository = ItemRepositoryImpl(dao, FakeItemApi { throw IOException("offline") })

    val items = repository.items.first { it.isNotEmpty() }

    assertEquals(listOf(Item(1, "Cached")), items)
  }

  @Test
  fun seedsSampleRowWhenOfflineAndEmpty() = runTest {
    val repository = ItemRepositoryImpl(FakeItemDao(), FakeItemApi { throw IOException("offline") })

    val items = repository.items.first { it.isNotEmpty() }

    assertEquals(listOf(Item(1, "Android")), items)
  }
  // @end
  // @end
  // @retrofit
  // @!room
  @Test
  fun emitsApiItems() = runTest {
    val repository = ItemRepositoryImpl(FakeItemApi { listOf(ItemDto(1, "First"), ItemDto(2, "Second")) })

    assertEquals(listOf(Item(1, "First"), Item(2, "Second")), repository.items.first())
  }

  @Test
  fun failsWhenApiFails() = runTest {
    val repository = ItemRepositoryImpl(FakeItemApi { throw IOException("offline") })

    val failure = runCatching { repository.items.first() }.exceptionOrNull()

    assertTrue(failure is IOException)
  }
  // @end
  // @end
}
// @room

private class FakeItemDao : ItemDao() {
  private val items = MutableStateFlow<List<ItemEntity>>(emptyList())

  override fun observeAll() = items.map { list -> list.sortedBy { it.id } }

  override suspend fun upsertAll(items: List<ItemEntity>) {
    this.items.value = (this.items.value.associateBy { it.id } + items.associateBy { it.id }).values.toList()
  }

  override suspend fun count() = items.value.size
}
// @end
// @retrofit

private class FakeItemApi(private val response: () -> List<ItemDto>) : ItemApi {
  override suspend fun items() = response()
}
// @end
// @end
