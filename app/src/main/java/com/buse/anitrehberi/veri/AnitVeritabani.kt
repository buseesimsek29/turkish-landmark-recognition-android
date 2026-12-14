package com.buse.anitrehberi.veri

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Kayit::class], version = 1, exportSchema = false)
abstract class AnitVeritabani : RoomDatabase() {

    abstract fun kayitDao(): KayitDao

    companion object {
        @Volatile
        private var ornek: AnitVeritabani? = null

        fun getir(context: Context): AnitVeritabani = ornek ?: synchronized(this) {
            ornek ?: Room.databaseBuilder(
                context.applicationContext,
                AnitVeritabani::class.java,
                "anit_rehberi.db"
            ).build().also { ornek = it }
        }
    }
}