package com.example.template.data.remote

import retrofit2.http.GET

interface ItemApi {
  @GET("todos?_limit=5")
  suspend fun items(): List<ItemDto>
}
