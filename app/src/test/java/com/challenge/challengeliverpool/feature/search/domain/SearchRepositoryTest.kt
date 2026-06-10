package com.challenge.challengeliverpool.feature.search.domain

import com.challenge.challengeliverpool.feature.search.data.SearchRemoteDataSource
import com.challenge.challengeliverpool.feature.search.domain.models.ProductModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchRepositoryTest {

    @Test
    fun `searchProducts delegates to remote data source`() = runBlocking {
        val expected = Result.success(
            listOf(
                ProductModel(
                    imageUrl = "https://img.test/product.jpg",
                    productDisplayName = "Tenis Test",
                    listPrice = 1200.0,
                    promoPrice = 999.0,
                    variantsColor = "Rojo"
                )
            )
        )

        val remoteDataSource = mockk<SearchRemoteDataSource>()
        coEvery { remoteDataSource.searchProducts("tenis", 2, false) } returns expected

        val repository = SearchRepository(remoteDataSource)

        val result = repository.searchProducts(
            query = "tenis",
            page = 2,
            minSortPrice = false
        )

        assertEquals(expected.getOrNull(), result.getOrNull())
        assertEquals(expected.exceptionOrNull()?.message, result.exceptionOrNull()?.message)
        coVerify(exactly = 1) { remoteDataSource.searchProducts("tenis", 2, false) }
    }

    @Test
    fun `searchProducts propagates failures`() = runBlocking {
        val remoteDataSource = mockk<SearchRemoteDataSource>()
        val expected = Result.failure<List<ProductModel>>(IllegalStateException("boom"))
        coEvery { remoteDataSource.searchProducts(any(), any(), any()) } returns expected

        val repository = SearchRepository(remoteDataSource)

        val result = repository.searchProducts(
            query = "tenis",
            page = 1,
            minSortPrice = null
        )

        assertEquals(expected.exceptionOrNull()?.message, result.exceptionOrNull()?.message)
    }
}
