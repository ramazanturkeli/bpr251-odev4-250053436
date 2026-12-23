package com.ramazanturkeli.kitapligim.ag

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryServis {
    @GET("search.json")
    suspend fun kitapAra(
        @Query("q") sorgu: String,
        @Query("limit") limit: Int = 15
    ): OpenLibraryAramaYaniti
}