package com.challenge.challengeliverpool.feature.search.di

import com.challenge.challengeliverpool.core.network.ApiService
import com.challenge.challengeliverpool.feature.search.data.SearchRemoteDataSource
import com.challenge.challengeliverpool.feature.search.domain.SearchProductsUseCase
import com.challenge.challengeliverpool.feature.search.domain.SearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SearchModule {

    @Provides
    @Singleton
    fun provideSearchRemoteDataSource(apiService: ApiService): SearchRemoteDataSource =
        SearchRemoteDataSource(apiService)

    @Provides
    @Singleton
    fun provideSearchRepository(searchRemoteDataSource: SearchRemoteDataSource): SearchRepository =
        SearchRepository(searchRemoteDataSource)

    @Provides
    @Singleton
    fun provideSearchProductsUseCase(searchRepository: SearchRepository): SearchProductsUseCase =
        SearchProductsUseCase(searchRepository)
}
