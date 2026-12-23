package com.ramazanturkeli.kitapligim.veri

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "kitaplar")
data class KitapKaydi(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ad: String,
    val yazar: String,
    val tur: String,
    val sayfaSayisi: Int,
    val okunanSayfa: Int = 0,
    val puan: Int? = null,
    val openLibraryAnahtari: String? = null
)