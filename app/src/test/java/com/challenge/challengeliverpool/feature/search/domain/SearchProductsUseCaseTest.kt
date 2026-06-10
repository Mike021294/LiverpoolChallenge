package com.challenge.challengeliverpool.feature.search.domain

import com.challenge.challengeliverpool.feature.search.domain.models.ProductModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchProductsUseCaseTest {

    @Test
    fun `searchProducts delegates to repository`() = runBlocking {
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

        val repository = mockk<SearchRepository>()
        coEvery { repository.searchProducts("tenis", 3, true) } returns expected

        val useCase = SearchProductsUseCase(repository)

        val result = useCase.searchProducts(
            query = "tenis",
            page = 3,
            minSortPrice = true
        )

        assertEquals(expected.getOrNull(), result.getOrNull())
        assertEquals(expected.exceptionOrNull()?.message, result.exceptionOrNull()?.message)
        coVerify(exactly = 1) { repository.searchProducts("tenis", 3, true) }
    }
}
