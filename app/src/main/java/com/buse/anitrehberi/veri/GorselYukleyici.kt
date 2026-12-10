package com.buse.anitrehberi.veri

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build

object GorselYukleyici {

    fun yukle(context: Context, uri: Uri, maks: Int = 1280): Bitmap? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val kaynak = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(kaynak) { cozucu, bilgi, _ ->
                val oran = maxOf(bilgi.size.width, bilgi.size.height).toFloat() / maks
                if (oran > 1f) {
                    cozucu.setTargetSize((bilgi.size.width / oran).toInt(), (bilgi.size.height / oran).toInt())
                }
                cozucu.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        }
    } catch (e: Exception) {
        null
    }
}