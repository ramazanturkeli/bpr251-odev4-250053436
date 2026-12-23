package com.ramazanturkeli.kitapligim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ramazanturkeli.kitapligim.ui.KitaplikEkrani
import com.ramazanturkeli.kitapligim.ui.KitaplikViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                var showClub by remember { mutableStateOf(false) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Button(
                            onClick = { showClub = !showClub },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(if (showClub) "Kitaplığıma Dön" else "Kitap Kulübü (Firebase)")
                        }

                        if (showClub) {
                            val clubViewModel = remember { ClubViewModel() }
                            ClubScreen(viewModel = clubViewModel)
                        } else {
                            val vm: KitaplikViewModel = viewModel()
                            KitaplikEkrani(viewModel = vm)
                        }
                    }
                }
            }
        }
    }
}