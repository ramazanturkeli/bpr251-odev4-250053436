package com.ramazanturkeli.kitapligim.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ramazanturkeli.kitapligim.ag.OpenLibraryIstemci
import com.ramazanturkeli.kitapligim.ag.OpenLibraryKitapDto
import com.ramazanturkeli.kitapligim.veri.AyarDeposu
import com.ramazanturkeli.kitapligim.veri.KitapKaydi
import com.ramazanturkeli.kitapligim.veri.KitaplikVeritabani
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KitaplikViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = KitaplikVeritabani.al(application).kitapDao()
    private val ayarDeposu = AyarDeposu(application)

    val seciliTur: StateFlow<String> = ayarDeposu.seciliTur
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "Tümü"
        )

    val kitaplar: StateFlow<List<KitapKaydi>> = combine(
        dao.tumKitaplar(),
        seciliTur
    ) { tumListe, tur ->
        if (tur == "Tümü") {
            tumListe
        } else {
            tumListe.filter { it.tur.equals(tur, ignoreCase = true) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _aramaSonuclari = MutableStateFlow<List<OpenLibraryKitapDto>>(emptyList())
    val aramaSonuclari: StateFlow<List<OpenLibraryKitapDto>> = _aramaSonuclari.asStateFlow()

    private val _yukleniyor = MutableStateFlow(false)
    val yukleniyor: StateFlow<Boolean> = _yukleniyor.asStateFlow()

    private val _hataMesaji = MutableStateFlow<String?>(null)
    val hataMesaji: StateFlow<String?> = _hataMesaji.asStateFlow()

    fun turSec(yeniTur: String) {
        viewModelScope.launch {
            ayarDeposu.seciliTurKaydet(yeniTur)
        }
    }

    fun openLibraryAra(sorgu: String) {
        val temizSorgu = sorgu.trim()
        if (temizSorgu.isEmpty()) return

        viewModelScope.launch {
            _yukleniyor.value = true
            _hataMesaji.value = null
            try {
                val yanit = OpenLibraryIstemci.servis.kitapAra(temizSorgu)
                _aramaSonuclari.value = yanit.docs
            } catch (e: Exception) {
                _hataMesaji.value = "Arama hatası: ${e.localizedMessage ?: "Bilinmeyen hata"}"
            } finally {
                _yukleniyor.value = false
            }
        }
    }

    fun kitapEkle(kitap: KitapKaydi) {
        viewModelScope.launch {
            dao.ekle(kitap)
        }
    }

    fun kitapGuncelle(kitap: KitapKaydi) {
        viewModelScope.launch {
            dao.guncelle(kitap)
        }
    }

    fun kitapSil(kitap: KitapKaydi) {
        viewModelScope.launch {
            dao.sil(kitap)
        }
    }

    fun openLibrarydenEkle(dto: OpenLibraryKitapDto) {
        viewModelScope.launch {
            val anahtar = dto.key.takeIf { it.isNotBlank() }
            if (anahtar != null && dao.anahtarIleBul(anahtar) != null) return@launch

            val yazarMetni = if (dto.yazarlar.isNotEmpty()) {
                dto.yazarlar.joinToString(", ")
            } else {
                "Bilinmeyen Yazar"
            }
            val turMetni = dto.subject.firstOrNull() ?: "Genel"

            dao.ekle(
                KitapKaydi(
                    ad = dto.title.ifBlank { "İsimsiz Kitap" },
                    yazar = yazarMetni,
                    tur = turMetni,
                    sayfaSayisi = dto.sayfaSayisi ?: 0,
                    okunanSayfa = 0,
                    puan = null,
                    openLibraryAnahtari = anahtar
                )
            )
        }
    }
}