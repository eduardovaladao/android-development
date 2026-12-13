package com.androiddevelopment.app.di

import com.androiddevelopment.app.data.repository.FirebaseAuthRepository
import com.androiddevelopment.app.data.repository.FirebaseCatalogRepository
import com.androiddevelopment.app.domain.repository.AuthRepository
import com.androiddevelopment.app.domain.repository.CatalogRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: FirebaseAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(
        impl: FirebaseCatalogRepository
    ): CatalogRepository
}