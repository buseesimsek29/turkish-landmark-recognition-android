package com.buse.anitrehberi.veri

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject

object AnitDeposu {

    private var anitlar: List<Anit>? = null

    fun tumAnitlar(context: Context): List<Anit> {
        anitlar?.let { return it }
        val metin = context.assets.open("anitlar.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val kok = JSONObject(metin)
        val liste = kok.keys().asSequence().sorted()
            .map { kod -> anitOku(kod, kok.getJSONObject(kod)) }
            .toList()
        anitlar = liste
        return liste
    }

    fun anit(context: Context, kod: String): Anit? =
        tumAnitlar(context).find { it.kod == kod }

    fun kapakFotografi(context: Context, kod: String): Bitmap? {
        val dosyalar = context.assets.list("referans/$kod")?.sorted() ?: return null
        val ilk = dosyalar.firstOrNull() ?: return null
        return context.assets.open("referans/$kod/$ilk").use { BitmapFactory.decodeStream(it) }
    }

    private fun anitOku(kod: String, j: JSONObject): Anit {
        val koordinat = j.getJSONArray("koordinat")
        val mimari = j.getJSONObject("mimari")
        return Anit(
            kod = kod,
            ad = j.getString("ad"),
            sehir = j.getString("sehir"),
            yer = j.getString("yer"),
            donem = j.getString("donem"),
            enlem = koordinat.getDouble(0),
            boylam = koordinat.getDouble(1),
            ozet = j.getString("ozet"),
            bilgiler = j.getJSONArray("bilgiler").nesneler()
                .map { Bilgi(it.getString("etiket"), it.getString("deger")) },
            genel = j.getJSONArray("genel").metinler(),
            ilginc = j.getString("ilginc"),
            tarihce = j.getJSONArray("tarihce").nesneler()
                .map { TarihOlayi(it.getString("yil"), it.getString("baslik"), it.getString("metin")) },
            mimariMetin = mimari.getString("metin"),
            mimariOzellikler = mimari.getJSONArray("ozellikler").nesneler()
                .map { MimariOzellik(it.getString("baslik"), it.getString("metin")) }
        )
    }

    private fun JSONArray.nesneler(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

    private fun JSONArray.metinler(): List<String> = (0 until length()).map { getString(it) }
}