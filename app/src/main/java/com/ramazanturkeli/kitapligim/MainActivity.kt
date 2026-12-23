package com.ramazanturkeli.kitapligim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ramazanturkeli.kitapligim.ui.KitaplikEkrani
import com.ramazanturkeli.kitapligim.ui.KitaplikViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val vm: KitaplikViewModel = viewModel()
                KitaplikEkrani(viewModel = vm)
            }
        }
    }
}