package com.example.template.di

import com.example.template.data.repository.ItemRepositoryImpl
import com.example.template.domain.repository.ItemRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
  @Binds
  @Singleton
  abstract fun bindItemRepository(repository: ItemRepositoryImpl): ItemRepository
}
