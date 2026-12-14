package com.buse.anitrehberi.veri

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KayitDao {

    @Insert
    fun ekle(kayit: Kayit): Long

    @Query("SELECT * FROM kayitlar ORDER BY zaman DESC")
    fun hepsi(): Flow<List<Kayit>>

    @Delete
    suspend fun sil(kayit: Kayit)

    @Query("DELETE FROM kayitlar")
    suspend fun hepsiniSil()
}