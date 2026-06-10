package com.challenge.challengeliverpool.feature.search.domain.models

data class ProductModel(
        val imageUrl: String,
        val productDisplayName: String,
        val listPrice: Double,
        val promoPrice: Double,
        val variantsColor: String)
