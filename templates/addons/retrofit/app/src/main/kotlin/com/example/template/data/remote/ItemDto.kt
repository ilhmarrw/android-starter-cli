package com.example.template.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class ItemDto(val id: Int, val title: String)
