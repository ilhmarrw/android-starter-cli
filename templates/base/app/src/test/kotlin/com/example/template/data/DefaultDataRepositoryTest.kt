// @room,retrofit
package com.example.template.data

// @room
import com.example.template.data.local.ItemDao
import com.example.template.data.local.ItemEntity
// @end
// @retrofit
// @!room
import com.example.template.data.remote.ItemApi
import com.example.template.data.remote.ItemDto
// @end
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
// @retrofit
// @!room
import java.io.IOException
// @end
// @end

class DefaultDataRepositoryTest {
  // @room
  @Test
  fun seedsSampleRowWhenEmpty() = runTest {
    val repository = DefaultDataRepository(FakeItemDao())

    val titles = repository.data.first { it.isNotEmpty() }

    assertEquals(listOf("Android"), titles)
  }
  // @end
  // @retrofit
  // @!room
  @Test
  fun emitsApiTitles() = runTest {
    val repository = DefaultDataRepository(FakeItemApi { listOf(ItemDto(1, "First"), ItemDto(2, "Second")) })

    assertEquals(listOf("First", "Second"), repository.data.first())
  }

  @Test
  fun failsWhenApiFails() = runTest {
    val repository = DefaultDataRepository(FakeItemApi { throw IOException("offline") })

    val failure = runCatching { repository.data.first() }.exceptionOrNull()

    assertTrue(failure is IOException)
  }
  // @end
  // @end
}
// @room

private class FakeItemDao : ItemDao {
  private val items = MutableStateFlow<List<ItemEntity>>(emptyList())

  override fun observeTitles() = items.map { list -> list.sortedBy { it.id }.map { it.title } }

  override suspend fun upsertAll(items: List<ItemEntity>) {
    this.items.value = (this.items.value.associateBy { it.id } + items.associateBy { it.id }).values.toList()
  }

  override suspend fun count() = items.value.size
}
// @end
// @retrofit
// @!room

private class FakeItemApi(private val response: () -> List<ItemDto>) : ItemApi {
  override suspend fun items() = response()
}
// @end
// @end
// @end
