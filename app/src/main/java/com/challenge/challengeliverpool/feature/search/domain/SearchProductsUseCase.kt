package com.challenge.challengeliverpool.feature.search.domain

class SearchProductsUseCase(private val searchRepository: SearchRepository) {

    suspend fun searchProducts(query: String, page: Int, minSortPrice: Boolean?) =
            searchRepository.searchProducts(query, page, minSortPrice)
}
