package com.example.template.data.local.base

import androidx.room.Upsert

abstract class BaseDao<T> {
  @Upsert
  abstract suspend fun upsertAll(items: List<T>)
}
