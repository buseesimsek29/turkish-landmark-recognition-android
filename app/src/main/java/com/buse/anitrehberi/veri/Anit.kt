package com.buse.anitrehberi.veri

data class Bilgi(val etiket: String, val deger: String)

data class TarihOlayi(val yil: String, val baslik: String, val metin: String)

data class MimariOzellik(val baslik: String, val metin: String)

data class Anit(
    val kod: String,
    val ad: String,
    val sehir: String,
    val yer: String,
    val donem: String,
    val enlem: Double,
    val boylam: Double,
    val ozet: String,
    val bilgiler: List<Bilgi>,
    val genel: List<String>,
    val ilginc: String,
    val tarihce: List<TarihOlayi>,
    val mimariMetin: String,
    val mimariOzellikler: List<MimariOzellik>
)