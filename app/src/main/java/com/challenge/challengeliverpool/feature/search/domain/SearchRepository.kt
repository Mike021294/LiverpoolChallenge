package com.challenge.challengeliverpool.feature.search.domain

import com.challenge.challengeliverpool.feature.search.data.SearchRemoteDataSource

class SearchRepository(private val searchRemoteDataSource: SearchRemoteDataSource) {

    suspend fun searchProducts(query: String, page: Int, minSortPrice: Boolean?) =
            searchRemoteDataSource.searchProducts(query, page, minSortPrice)
}
