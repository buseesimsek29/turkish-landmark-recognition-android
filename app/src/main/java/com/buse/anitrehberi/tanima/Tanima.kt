package com.buse.anitrehberi.tanima

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.calib3d.Calib3d
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.MatOfDMatch
import org.opencv.core.MatOfKeyPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.features2d.BFMatcher
import org.opencv.features2d.ORB
import org.opencv.imgproc.Imgproc

data class Sonuc(val kod: String, val inlier: Int)

object Tanima {

    private const val ORAN = 0.75f
    private const val ESIK = 10
    private const val MAKS_BOYUT = 1024

    private class Referans(val kod: String, val noktalar: List<Point>, val tanimlayici: Mat)

    private var referanslar: List<Referans>? = null
    private lateinit var orb: ORB
    private lateinit var eslestirici: BFMatcher

    @Synchronized
    fun tani(context: Context, foto: Bitmap): Sonuc? {
        val liste = referanslar ?: hazirla(context.applicationContext).also { referanslar = it }
        val (noktalar, tanimlayici) = ozellikCikar(foto) ?: return null
        val puanlar = liste
            .map { Sonuc(it.kod, inlierSay(noktalar, tanimlayici, it)) }
            .groupBy { it.kod }
            .mapValues { (_, sonuclar) -> sonuclar.maxOf { it.inlier } }
        tanimlayici.release()
        Log.d("Tanima", "referans=${liste.size} nokta=${noktalar.size} puanlar=$puanlar")
        val enIyi = puanlar.maxByOrNull { it.value } ?: return null
        return Sonuc(enIyi.key, enIyi.value).takeIf { it.inlier >= ESIK }

    }

    @Synchronized
    fun onYukle(context: Context) {
        if (referanslar == null) referanslar = hazirla(context.applicationContext)
    }

    private fun hazirla(context: Context): List<Referans> {
        OpenCVLoader.initLocal()
        orb = ORB.create(2000)
        eslestirici = BFMatcher.create(Core.NORM_HAMMING)
        val varliklar = context.assets
        return varliklar.list("referans").orEmpty().sorted().flatMap { kod ->
            varliklar.list("referans/$kod").orEmpty().sorted().mapNotNull { ad ->
                varliktanOku(context, "referans/$kod/$ad")
                    ?.let { ozellikCikar(it) }
                    ?.let { (noktalar, tanimlayici) -> Referans(kod, noktalar, tanimlayici) }
            }
        }
    }

    private fun varliktanOku(context: Context, yol: String): Bitmap? {
        val olcu = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(yol).use { BitmapFactory.decodeStream(it, null, olcu) }
        var ornek = 1
        while (maxOf(olcu.outWidth, olcu.outHeight) / (ornek * 2) >= MAKS_BOYUT) ornek *= 2
        val secenek = BitmapFactory.Options().apply { inSampleSize = ornek }
        return context.assets.open(yol).use { BitmapFactory.decodeStream(it, null, secenek) }
    }

    private fun ozellikCikar(foto: Bitmap): Pair<List<Point>, Mat>? {
        val renkli = Mat()
        Utils.bitmapToMat(foto, renkli)
        val gri = Mat()
        Imgproc.cvtColor(renkli, gri, Imgproc.COLOR_RGBA2GRAY)
        renkli.release()

        val olcek = MAKS_BOYUT.toDouble() / maxOf(gri.cols(), gri.rows())
        if (olcek < 1.0) Imgproc.resize(gri, gri, Size(), olcek, olcek, Imgproc.INTER_AREA)

        val kontrast = Mat()
        Imgproc.createCLAHE(2.0, Size(8.0, 8.0)).apply(gri, kontrast)
        val yumusak = Mat()
        Imgproc.bilateralFilter(kontrast, yumusak, 9, 75.0, 75.0)

        val anahtarlar = MatOfKeyPoint()
        val tanimlayici = Mat()
        orb.detectAndCompute(yumusak, Mat(), anahtarlar, tanimlayici)
        val noktalar = anahtarlar.toArray().map { it.pt }
        listOf(gri, kontrast, yumusak, anahtarlar).forEach { it.release() }

        if (tanimlayici.empty()) return null
        return noktalar to tanimlayici
    }
    private fun inlierSay(noktalar: List<Point>, tanimlayici: Mat, referans: Referans): Int {
        val eslesmeler = mutableListOf<MatOfDMatch>()
        eslestirici.knnMatch(tanimlayici, referans.tanimlayici, eslesmeler, 2)
        val iyiler = eslesmeler.mapNotNull { eslesme ->
            val ikili = eslesme.toArray()
            if (ikili.size == 2 && ikili[0].distance < ORAN * ikili[1].distance) ikili[0] else null
        }
        eslesmeler.forEach { it.release() }
        if (iyiler.size < ESIK) return 0

        val kaynak = MatOfPoint2f(*iyiler.map { noktalar[it.queryIdx] }.toTypedArray())
        val hedef = MatOfPoint2f(*iyiler.map { referans.noktalar[it.trainIdx] }.toTypedArray())
        val maske = Mat()
        val homografi = Calib3d.findHomography(kaynak, hedef, Calib3d.RANSAC, 5.0, maske)
        val inlier = if (homografi.empty()) 0 else Core.countNonZero(maske)
        listOf(kaynak, hedef, maske, homografi).forEach { it.release() }
        return inlier
    }
}