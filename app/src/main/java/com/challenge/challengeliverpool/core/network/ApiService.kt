package com.challenge.challengeliverpool.core.network

import com.challenge.challengeliverpool.feature.search.data.model.PlpApiResponse
import retrofit2.http.GET
import retrofit2.http.Url

interface ApiService {

    @GET
    suspend fun search(@Url url: String): PlpApiResponse
}
