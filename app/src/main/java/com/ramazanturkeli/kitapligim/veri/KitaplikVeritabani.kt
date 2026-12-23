package com.ramazanturkeli.kitapligim.veri

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(entities = [KitapKaydi::class], version = 1, exportSchema = false)
abstract class KitaplikVeritabani : RoomDatabase() {
    abstract fun kitapDao(): KitapDao

    companion object {
        @Volatile
        private var ornek: KitaplikVeritabani? = null

        fun al(context: Context): KitaplikVeritabani =
            ornek ?: synchronized(this) {
                ornek ?: olustur(context).also { ornek = it }
            }

        private fun olustur(context: Context): KitaplikVeritabani {
            val uygulamaContext = context.applicationContext
            return Room.databaseBuilder<KitaplikVeritabani>(
                context = uygulamaContext,
                name = uygulamaContext.getDatabasePath("kitaplik.db").absolutePath
            )
                .setDriver(AndroidSQLiteDriver())
                .build()
        }
    }
}