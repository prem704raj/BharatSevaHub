package com.bharatseva.hub.data

import com.bharatseva.hub.model.CatalogDocument
import retrofit2.http.GET
import retrofit2.http.Url

interface CatalogApi {
    @GET
    suspend fun fetch(@Url url: String): CatalogDocument
}
