// @room,retrofit
package com.example.template.data.mapper

// @room
import com.example.template.data.local.ItemEntity
// @end
// @retrofit
import com.example.template.data.remote.ItemDto
// @end
import com.example.template.domain.model.Item
// @room

fun ItemEntity.toDomain(): Item = Item(id, title)
// @end
// @retrofit
// @room

fun ItemDto.toEntity(): ItemEntity = ItemEntity(id, title)
// @end
// @end
// @retrofit
// @!room

fun ItemDto.toDomain(): Item = Item(id, title)
// @end
// @end
// @end
