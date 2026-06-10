package com.challenge.challengeliverpool.feature.search.data.model

import com.challenge.challengeliverpool.feature.search.domain.models.ProductModel
import com.google.gson.annotations.SerializedName

data class PlpApiResponse(@SerializedName("plpResults") val plpResultsApiResponse: PlpResultsApiResponse)


data class PlpResultsApiResponse(@SerializedName("records") val productApiResponses: List<ProductApiResponse>?)

data class ProductApiResponse(
        @SerializedName("lgImage") val lgImage: String?,
        @SerializedName("productDisplayName") val productDisplayName: String?,
        @SerializedName("listPrice") val listPrice: Double?,
        @SerializedName("promoPrice") val promoPrice: Double?,
        @SerializedName("variantsColor") val variantsColorApiResponse: List<VariantsColorApiResponse>?)

data class VariantsColorApiResponse(@SerializedName("colorName") val colorName: String?)

fun List<ProductApiResponse>.toProductModel() = map { it.toProductModel() }

private fun ProductApiResponse.toProductModel() = ProductModel(
        imageUrl = lgImage.orEmpty(),
        productDisplayName = productDisplayName.orEmpty(),
        listPrice = listPrice ?: DEFAULT_DOUBLE_VALUE,
        promoPrice = promoPrice ?: DEFAULT_DOUBLE_VALUE,
        variantsColor = variantsColorApiResponse.toVariantColorString())

private fun List<VariantsColorApiResponse>?.toVariantColorString() = StringBuilder().apply {
    this@toVariantColorString?.onEach {
        append(it.colorName)
        if (it != this@toVariantColorString.last()) {
            append(", ")
        }
    }
}.toString()

private const val DEFAULT_DOUBLE_VALUE = 0.0
