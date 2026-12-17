// di/RepositoryModule.kt
package com.robles.shopapp.di

import com.robles.shopapp.data.repository.AuthRepositoryImpl
import com.robles.shopapp.data.repository.CategoryRepositoryImpl
import com.robles.shopapp.domain.repository.AuthRepository
import com.robles.shopapp.domain.repository.CategoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository
}
