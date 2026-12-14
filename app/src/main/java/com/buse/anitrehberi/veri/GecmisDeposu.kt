package com.buse.anitrehberi.veri

import android.content.Context
import android.graphics.Bitmap
import java.io.File

object GecmisDeposu {

    private fun klasor(context: Context) = File(context.filesDir, "gecmis").apply { mkdirs() }

    fun kaydet(context: Context, foto: Bitmap, anitKodu: String?, inlier: Int) {
        val zaman = System.currentTimeMillis()
        val dosya = File(klasor(context), "kayit_$zaman.jpg")
        dosya.outputStream().use { foto.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        AnitVeritabani.getir(context).kayitDao().ekle(
            Kayit(anitKodu = anitKodu, inlier = inlier, fotoYolu = dosya.absolutePath, zaman = zaman)
        )
    }

    suspend fun sil(context: Context, kayit: Kayit) {
        AnitVeritabani.getir(context).kayitDao().sil(kayit)
        File(kayit.fotoYolu).delete()
    }

    suspend fun hepsiniSil(context: Context) {
        AnitVeritabani.getir(context).kayitDao().hepsiniSil()
        klasor(context).listFiles()?.forEach { it.delete() }
    }
}