package com.ramazanturkeli.kitapligim.ag

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryAramaYaniti(
    val docs: List<OpenLibraryKitapDto> = emptyList()
)

@Serializable
data class OpenLibraryKitapDto(
    val key: String = "",
    val title: String = "",
    @SerialName("author_name") val yazarlar: List<String> = emptyList(),
    @SerialName("number_of_pages_median") val sayfaSayisi: Int? = null,
    val subject: List<String> = emptyList()
)