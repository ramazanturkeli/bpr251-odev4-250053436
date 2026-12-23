package com.ramazanturkeli.kitapligim.ag

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object OpenLibraryIstemci {
    private const val TEMEL_URL = "https://openlibrary.org/"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    val servis: OpenLibraryServis by lazy {
        Retrofit.Builder()
            .baseUrl(TEMEL_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(OpenLibraryServis::class.java)
    }
}