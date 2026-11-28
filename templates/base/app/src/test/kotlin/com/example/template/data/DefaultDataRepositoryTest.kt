// @room
package com.example.template.data

import com.example.template.data.local.ItemDao
import com.example.template.data.local.ItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultDataRepositoryTest {
  @Test
  fun seedsSampleRowWhenEmpty() = runTest {
    val repository = DefaultDataRepository(FakeItemDao())

    val titles = repository.data.first { it.isNotEmpty() }

    assertEquals(listOf("Android"), titles)
  }
}

private class FakeItemDao : ItemDao {
  private val items = MutableStateFlow<List<ItemEntity>>(emptyList())

  override fun observeTitles() = items.map { list -> list.sortedBy { it.id }.map { it.title } }

  override suspend fun upsertAll(items: List<ItemEntity>) {
    this.items.value = (this.items.value.associateBy { it.id } + items.associateBy { it.id }).values.toList()
  }

  override suspend fun count() = items.value.size
}
// @end
