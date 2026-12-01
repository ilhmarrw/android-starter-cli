package com.example.template.data.local

import androidx.room.Dao
import androidx.room.Query
import com.example.template.data.local.base.BaseDao
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ItemDao : BaseDao<ItemEntity>() {
  @Query("SELECT * FROM items ORDER BY id")
  abstract fun observeAll(): Flow<List<ItemEntity>>

  @Query("SELECT COUNT(*) FROM items")
  abstract suspend fun count(): Int
}
