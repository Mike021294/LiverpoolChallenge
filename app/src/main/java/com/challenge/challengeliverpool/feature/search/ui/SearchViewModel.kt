@file:OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)


package com.challenge.challengeliverpool.feature.search.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.Pager
import androidx.paging.cachedIn
import com.challenge.challengeliverpool.feature.search.domain.SearchProductsUseCase
import com.challenge.challengeliverpool.feature.search.domain.models.ProductModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchProductsUseCase: SearchProductsUseCase
) : ViewModel() {

    private companion object {
        const val RESULTS_PAGE_SIZE = 56
        const val INITIAL_LOAD_SIZE = 56
        const val PREFETCH_DISTANCE = 5
    }

    private val _query = MutableStateFlow("")
    val query: StateFlow<String>
        get() = _query.asStateFlow()

    private val _minSortPrice = MutableStateFlow<Boolean?>(null)

    val items: kotlinx.coroutines.flow.Flow<PagingData<ProductModel>> =
        combine(_query, _minSortPrice) { query, minSortPrice ->
            query.trim() to minSortPrice
        }.debounce(500L)
        .flatMapLatest { (query, minSortPrice) ->
            if (query.isBlank()) {
                flowOf(PagingData.empty())
            } else {
                Pager(
                    config = PagingConfig(
                        pageSize = RESULTS_PAGE_SIZE,
                        initialLoadSize = INITIAL_LOAD_SIZE,
                        prefetchDistance = PREFETCH_DISTANCE
                    ),
                    pagingSourceFactory = {
                        LiverpoolPagingSource(
                            searchProductsUseCase = searchProductsUseCase,
                            query = query,
                            minSortPrice = minSortPrice
                        )
                    }
                ).flow
            }
        }.cachedIn(viewModelScope)

    fun onQueryChange(query: String) {
        _query.value = query
    }

    fun setMinSortPrice(minSortPrice: Boolean?) {
        _minSortPrice.value = minSortPrice
    }
}
