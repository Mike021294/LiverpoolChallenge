package com.challenge.challengeliverpool.feature.search.data

import com.challenge.challengeliverpool.core.network.ApiService
import com.challenge.challengeliverpool.feature.search.data.model.PlpApiResponse
import com.challenge.challengeliverpool.feature.search.data.model.PlpResultsApiResponse
import com.challenge.challengeliverpool.feature.search.data.model.ProductApiResponse
import com.challenge.challengeliverpool.feature.search.data.model.VariantsColorApiResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchRemoteDataSourceTest {

    @Test
    fun `searchProducts builds expected url and maps response`() = runBlocking {
        val apiService = mockk<ApiService>()
        val urlSlot = slot<String>()

        coEvery { apiService.search(capture(urlSlot)) } returns PlpApiResponse(
            plpResultsApiResponse = PlpResultsApiResponse(
                productApiResponses = listOf(
                    ProductApiResponse(
                        lgImage = "https://img.test/product.jpg",
                        productDisplayName = "Tenis Test",
                        listPrice = 1200.0,
                        promoPrice = 999.0,
                        variantsColorApiResponse = listOf(
                            VariantsColorApiResponse(colorName = "Rojo")
                        )
                    )
                )
            )
        )

        val dataSource = SearchRemoteDataSource(apiService)

        val result = dataSource.searchProducts(
            query = "tenis",
            page = 1,
            minSortPrice = true
        )

        assertTrue(result.isSuccess)
        assertEquals(
            "https://shoppapp.liverpool.com.mx/appclienteservices/services/v3/plp?search-string=tenis&page-number=1&minSortPrice%7C0=",
            urlSlot.captured
        )
        assertEquals(1, result.getOrNull()?.size)
        assertEquals("Tenis Test", result.getOrNull()?.first()?.productDisplayName)

        coVerify(exactly = 1) { apiService.search(any()) }
    }

    @Test
    fun `searchProducts returns failure when api throws`() = runBlocking {
        val apiService = mockk<ApiService>()
        coEvery { apiService.search(any()) } throws IllegalStateException("network error")

        val dataSource = SearchRemoteDataSource(apiService)

        val result = dataSource.searchProducts(
            query = "tenis",
            page = 1,
            minSortPrice = null
        )

        assertTrue(result.isFailure)
    }
}
