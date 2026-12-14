package com.buse.anitrehberi.veri

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kayitlar")
data class Kayit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val anitKodu: String?,
    val inlier: Int,
    val fotoYolu: String,
    val zaman: Long
)