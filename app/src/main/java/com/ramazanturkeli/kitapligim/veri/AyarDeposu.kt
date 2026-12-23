package com.ramazanturkeli.kitapligim.veri

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.ayarDeposu by preferencesDataStore(name = "ayarlar")

object AyarAnahtarlari {
    val SECILI_TUR = stringPreferencesKey("secili_tur")
}

class AyarDeposu(private val context: Context) {
    val seciliTur: Flow<String> = context.ayarDeposu.data.map { ayarlar ->
        ayarlar[AyarAnahtarlari.SECILI_TUR] ?: "Tümü"
    }

    suspend fun seciliTurKaydet(tur: String) {
        context.ayarDeposu.edit { ayarlar ->
            ayarlar[AyarAnahtarlari.SECILI_TUR] = tur
        }
    }
}