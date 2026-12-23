package com.ramazanturkeli.kitapligim.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ramazanturkeli.kitapligim.ag.OpenLibraryKitapDto
import com.ramazanturkeli.kitapligim.veri.KitapKaydi

private val TURLER = listOf("Tümü", "Genel", "Roman", "Bilim", "Tarih")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitaplikEkrani(viewModel: KitaplikViewModel) {
    val kitaplar by viewModel.kitaplar.collectAsState()
    val seciliTur by viewModel.seciliTur.collectAsState()
    val aramaSonuclari by viewModel.aramaSonuclari.collectAsState()
    val yukleniyor by viewModel.yukleniyor.collectAsState()
    val hataMesaji by viewModel.hataMesaji.collectAsState()

    var seciliSekme by remember { mutableIntStateOf(0) }
    var ekleDialogAcik by remember { mutableStateOf(false) }
    var duzenlenecekKitap by remember { mutableStateOf<KitapKaydi?>(null) }
    var silinecekKitap by remember { mutableStateOf<KitapKaydi?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Kitaplığım") })
        },
        floatingActionButton = {
            if (seciliSekme == 0) {
                FloatingActionButton(onClick = { ekleDialogAcik = true }) {
                    Text("+")
                }
            }
        }
    ) { icBosluk ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
        ) {
            TabRow(selectedTabIndex = seciliSekme) {
                Tab(
                    selected = seciliSekme == 0,
                    onClick = { seciliSekme = 0 },
                    text = { Text("Kitaplığım (${kitaplar.size})") }
                )
                Tab(
                    selected = seciliSekme == 1,
                    onClick = { seciliSekme = 1 },
                    text = { Text("Open Library") }
                )
            }

            if (seciliSekme == 0) {
                KitaplikSekmesi(
                    kitaplar = kitaplar,
                    seciliTur = seciliTur,
                    onTurSec = viewModel::turSec,
                    onDuzenle = { duzenlenecekKitap = it },
                    onSil = { silinecekKitap = it }
                )
            } else {
                OpenLibrarySekmesi(
                    sonuclar = aramaSonuclari,
                    yukleniyor = yukleniyor,
                    hataMesaji = hataMesaji,
                    onAra = viewModel::openLibraryAra,
                    onEkle = viewModel::openLibrarydenEkle
                )
            }
        }
    }

    if (ekleDialogAcik) {
        KitapEkleDialog(
            onKapat = { ekleDialogAcik = false },
            onKaydet = { yeniKitap ->
                viewModel.kitapEkle(yeniKitap)
                ekleDialogAcik = false
            }
        )
    }

    duzenlenecekKitap?.let { kitap ->
        KitapDuzenleDialog(
            kitap = kitap,
            onKapat = { duzenlenecekKitap = null },
            onKaydet = { guncel ->
                viewModel.kitapGuncelle(guncel)
                duzenlenecekKitap = null
            }
        )
    }

    silinecekKitap?.let { kitap ->
        AlertDialog(
            onDismissRequest = { silinecekKitap = null },
            title = { Text("Kitabı Sil") },
            text = { Text("\"${kitap.ad}\" kaydını silmek istiyor musunuz?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.kitapSil(kitap)
                    silinecekKitap = null
                }) { Text("Sil") }
            },
            dismissButton = {
                TextButton(onClick = { silinecekKitap = null }) { Text("İptal") }
            }
        )
    }
}

@Composable
private fun KitaplikSekmesi(
    kitaplar: List<KitapKaydi>,
    seciliTur: String,
    onTurSec: (String) -> Unit,
    onDuzenle: (KitapKaydi) -> Unit,
    onSil: (KitapKaydi) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TURLER) { tur ->
                FilterChip(
                    selected = seciliTur.equals(tur, ignoreCase = true),
                    onClick = { onTurSec(tur) },
                    label = { Text(tur) }
                )
            }
        }

        if (kitaplar.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Bu filtrede kayıtlı kitap yok.")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(kitaplar, key = { it.id }) { kitap ->
                    val ilerleme = if (kitap.sayfaSayisi > 0) {
                        (kitap.okunanSayfa.toFloat() / kitap.sayfaSayisi).coerceIn(0f, 1f)
                    } else {
                        0f
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(kitap.ad, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${kitap.yazar} • ${kitap.tur}", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Okunan: ${kitap.okunanSayfa} / ${kitap.sayfaSayisi} sayfa" +
                                        (kitap.puan?.let { " • Puan: $it/10" } ?: ""),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { ilerleme },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onDuzenle(kitap) }) {
                                    Text("Güncelle")
                                }
                                TextButton(onClick = { onSil(kitap) }) {
                                    Text("Sil")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpenLibrarySekmesi(
    sonuclar: List<OpenLibraryKitapDto>,
    yukleniyor: Boolean,
    hataMesaji: String?,
    onAra: (String) -> Unit,
    onEkle: (OpenLibraryKitapDto) -> Unit
) {
    var sorgu by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = sorgu,
                onValueChange = { sorgu = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("Kitap veya yazar ara") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { onAra(sorgu) }) {
                Text("Ara")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (yukleniyor) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
        }

        hataMesaji?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sonuclar, key = { it.key.ifBlank { it.title } + it.yazarlar.firstOrNull().orEmpty() }) { dto ->
                val yazar = if (dto.yazarlar.isNotEmpty()) dto.yazarlar.joinToString(", ") else "Bilinmeyen Yazar"
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dto.title.ifBlank { "İsimsiz Kitap" }, fontWeight = FontWeight.Bold)
                            Text(yazar, style = MaterialTheme.typography.bodySmall)
                            Text("Sayfa: ${dto.sayfaSayisi ?: 0}", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { onEkle(dto) }) {
                            Text("Ekle")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KitapEkleDialog(
    onKapat: () -> Unit,
    onKaydet: (KitapKaydi) -> Unit
) {
    var ad by remember { mutableStateOf("") }
    var yazar by remember { mutableStateOf("") }
    var tur by remember { mutableStateOf("Genel") }
    var sayfaText by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onKapat,
        title = { Text("Yeni Kitap Ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = ad, onValueChange = { ad = it }, label = { Text("Kitap Adı") })
                OutlinedTextField(value = yazar, onValueChange = { yazar = it }, label = { Text("Yazar") })
                OutlinedTextField(value = tur, onValueChange = { tur = it }, label = { Text("Tür") })
                OutlinedTextField(value = sayfaText, onValueChange = { sayfaText = it }, label = { Text("Sayfa Sayısı") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (ad.isNotBlank()) {
                        onKaydet(
                            KitapKaydi(
                                ad = ad.trim(),
                                yazar = yazar.ifBlank { "Bilinmeyen Yazar" }.trim(),
                                tur = tur.ifBlank { "Genel" }.trim(),
                                sayfaSayisi = sayfaText.toIntOrNull() ?: 0
                            )
                        )
                    }
                }
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onKapat) { Text("İptal") }
        }
    )
}

@Composable
private fun KitapDuzenleDialog(
    kitap: KitapKaydi,
    onKapat: () -> Unit,
    onKaydet: (KitapKaydi) -> Unit
) {
    var okunanText by remember { mutableStateOf(kitap.okunanSayfa.toString()) }
    var puanText by remember { mutableStateOf(kitap.puan?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onKapat,
        title = { Text(kitap.ad) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = okunanText,
                    onValueChange = { okunanText = it },
                    label = { Text("Okunan Sayfa (Toplam: ${kitap.sayfaSayisi})") }
                )
                OutlinedTextField(
                    value = puanText,
                    onValueChange = { puanText = it },
                    label = { Text("Puan (1-10, opsiyonel)") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val yeniOkunan = (okunanText.toIntOrNull() ?: kitap.okunanSayfa).coerceAtLeast(0)
                    val yeniPuan = puanText.toIntOrNull()?.coerceIn(1, 10)
                    onKaydet(
                        kitap.copy(
                            okunanSayfa = yeniOkunan,
                            puan = yeniPuan
                        )
                    )
                }
            ) {
                Text("Güncelle")
            }
        },
        dismissButton = {
            TextButton(onClick = onKapat) { Text("İptal") }
        }
    )
}