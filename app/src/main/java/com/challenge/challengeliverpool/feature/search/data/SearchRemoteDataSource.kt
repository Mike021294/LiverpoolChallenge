package com.challenge.challengeliverpool.feature.search.data

import com.challenge.challengeliverpool.core.network.ApiService
import com.challenge.challengeliverpool.feature.search.data.model.toProductModel
import com.challenge.challengeliverpool.feature.search.domain.models.ProductModel
import okhttp3.HttpUrl.Companion.toHttpUrl

class SearchRemoteDataSource(private val apiService: ApiService) {

    suspend fun searchProducts(query: String, page: Int, minSortPrice: Boolean?): Result<List<ProductModel>> = try {

        val urlBuilder = "https://shoppapp.liverpool.com.mx/appclienteservices/services/v3/plp"
            .toHttpUrl()
            .newBuilder()
            .addQueryParameter("search-string", query)
            .addQueryParameter("page-number", page.toString())

        minSortPrice?.let { isMin ->
            val sortFlag = if (isMin) "minSortPrice%7C0" else "minSortPrice%7C1"
            urlBuilder.addEncodedQueryParameter(sortFlag, "")
        }

        val url = urlBuilder.build().toString()

        val result = apiService.search(url = url)
        Result.success(result.plpResultsApiResponse.productApiResponses?.toProductModel().orEmpty())
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
