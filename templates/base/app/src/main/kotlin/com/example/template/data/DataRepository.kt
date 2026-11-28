package com.example.template.data

// @hilt
import javax.inject.Inject
// @end
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface DataRepository {
  val data: Flow<List<String>>
}

// @hilt
class DefaultDataRepository @Inject constructor() : DataRepository {
// @end
// @!hilt
class DefaultDataRepository : DataRepository {
// @end
  override val data: Flow<List<String>> = flowOf(listOf("Android"))
}
