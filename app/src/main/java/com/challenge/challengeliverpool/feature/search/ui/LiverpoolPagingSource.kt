package com.challenge.challengeliverpool.feature.search.ui

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.challenge.challengeliverpool.feature.search.domain.SearchProductsUseCase
import com.challenge.challengeliverpool.feature.search.domain.models.ProductModel

class LiverpoolPagingSource(
    private val searchProductsUseCase: SearchProductsUseCase,
    private val query: String,
    private val minSortPrice: Boolean?
    ) : PagingSource<Int, ProductModel>() {

    private companion object {
        const val DEFAULT_PAGE_NUMBER = 1
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ProductModel> {
        val page = params.key ?: DEFAULT_PAGE_NUMBER

        return try {
            val result = searchProductsUseCase.searchProducts(
                query = query,
                page = page,
                minSortPrice = minSortPrice
            )

            when {
                result.isSuccess -> {
                    val products = result.getOrDefault(emptyList())
                    LoadResult.Page(
                        data = products,
                        prevKey = if (page == DEFAULT_PAGE_NUMBER) null else page - 1,
                        nextKey = if (products.isEmpty() || products.size < params.loadSize) null else page + 1
                    )
                }

                else -> LoadResult.Error(result.exceptionOrNull() ?: IllegalStateException("Unknown error"))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ProductModel>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(DEFAULT_PAGE_NUMBER)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(DEFAULT_PAGE_NUMBER)
        }
    }
}
