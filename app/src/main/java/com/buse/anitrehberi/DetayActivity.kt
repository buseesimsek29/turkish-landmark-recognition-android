package com.buse.anitrehberi

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.buse.anitrehberi.databinding.ActivityDetayBinding
import com.buse.anitrehberi.databinding.ItemBilgiBinding
import com.buse.anitrehberi.databinding.ItemOzellikBinding
import com.buse.anitrehberi.databinding.ItemTarihceBinding
import com.buse.anitrehberi.tanima.Tanima
import com.buse.anitrehberi.veri.Anit
import com.buse.anitrehberi.veri.AnitDeposu
import com.buse.anitrehberi.veri.GecmisDeposu
import com.buse.anitrehberi.veri.GorselYukleyici
import com.google.android.material.tabs.TabLayout
import java.util.Locale

class DetayActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var baglama: ActivityDetayBinding
    private lateinit var anit: Anit
    private var konusucu: TextToSpeech? = null
    private var sesHazir = false
    private val turkce = Locale.forLanguageTag("tr-TR")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        baglama = ActivityDetayBinding.inflate(layoutInflater)
        setContentView(baglama.root)
        ViewCompat.setOnApplyWindowInsetsListener(baglama.root) { v, insets ->
            val sistem = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sistem.left, 0, sistem.right, sistem.bottom)
            baglama.btnGeri.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = sistem.top + dp(12)
            }
            insets
        }

        baglama.btnGeri.setOnClickListener { finish() }
        baglama.btnYeniFoto.setOnClickListener { finish() }
        baglama.btnHarita.setOnClickListener { haritadaAc() }
        baglama.btnSesli.setOnClickListener { sesliOku() }
        sekmeleriKur()

        val fotoUri = intent.getStringExtra(EXTRA_FOTO)
        if (fotoUri != null) {
            fotografiIsle(fotoUri)
        } else {
            val bulunan = intent.getStringExtra(EXTRA_KOD)?.let { AnitDeposu.anit(this, it) }
            if (bulunan == null) {
                finish()
                return
            }
            anit = bulunan
            baglama.ivFoto.setImageBitmap(AnitDeposu.kapakFotografi(this, anit.kod))
            anitiGoster()
        }

        konusucu = TextToSpeech(this, this)
    }

    private fun fotografiIsle(uriMetni: String) {
        val foto = GorselYukleyici.yukle(this, uriMetni.toUri())
        if (foto == null) {
            Toast.makeText(this, R.string.gorsel_okunamadi, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        baglama.ivFoto.setImageBitmap(foto)
        incelemeGoster()

        Thread {
            val sonuc = try {
                Tanima.tani(applicationContext, foto)
            } catch (e: Exception) {
                Log.e("Tanima", "hata", e)
                null
            }
            val bulunan = sonuc?.let { AnitDeposu.anit(applicationContext, it.kod) }
            try {
                GecmisDeposu.kaydet(applicationContext, foto, bulunan?.kod, sonuc?.inlier ?: 0)
            } catch (e: Exception) {
                Log.e("Tanima", "kayit", e)
            }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                baglama.ilerleme.visibility = View.GONE
                if (sonuc == null || bulunan == null) {
                    taninamadiGoster()
                } else {
                    anit = bulunan
                    tanindiGoster(sonuc.inlier)
                }
            }
        }.start()
    }

    private fun icerikParcalari(): List<View> = listOf(
        baglama.tvYer, baglama.llBilgiler, baglama.llEylemler, baglama.tabLayout, baglama.cizgiSekme
    )

    private fun paneller(): List<View> = listOf(
        baglama.panelGenel, baglama.panelTarihce, baglama.panelMimari
    )

    private fun incelemeGoster() {
        rozetAyarla(getString(R.string.inceleniyor), R.drawable.arka_rozet, R.color.ikincil)
        baglama.tvAd.setText(R.string.inceleniyor_baslik)
        baglama.tvOzet.setText(R.string.inceleniyor_aciklama)
        (icerikParcalari() + paneller()).forEach { it.visibility = View.GONE }
        baglama.ilerleme.visibility = View.VISIBLE
    }

    private fun tanindiGoster(inlier: Int) {
        rozetAyarla(getString(R.string.tanindi_puan, inlier), R.drawable.arka_rozet_iyi, R.color.vurgu)
        icerikParcalari().forEach { it.visibility = View.VISIBLE }
        anitiGoster()
        paneliGoster(baglama.tabLayout.selectedTabPosition)
    }

    private fun taninamadiGoster() {
        rozetAyarla(getString(R.string.anit_bulunamadi), R.drawable.arka_rozet_uyari, R.color.uyari)
        baglama.tvAd.setText(R.string.taninamadi_baslik)
        baglama.tvOzet.setText(R.string.taninamadi_aciklama)
        (icerikParcalari() + paneller()).forEach { it.visibility = View.GONE }
        baglama.btnYeniFoto.visibility = View.VISIBLE
    }

    private fun rozetAyarla(metin: String, arkaPlan: Int, renk: Int) {
        baglama.tvRozet.text = metin
        baglama.tvRozet.setBackgroundResource(arkaPlan)
        baglama.tvRozet.setTextColor(ContextCompat.getColor(this, renk))
    }

    private fun anitiGoster() {
        baglama.tvYer.text = getString(R.string.sehir_donem, anit.yer, anit.donem)
        baglama.tvAd.text = anit.ad
        baglama.tvOzet.text = anit.ozet
        bilgileriGoster()

        baglama.llGenel.removeAllViews()
        anit.genel.forEach { baglama.llGenel.addView(paragrafOlustur(it)) }
        baglama.tvIlginc.text = anit.ilginc

        baglama.panelTarihce.removeAllViews()
        anit.tarihce.forEachIndexed { i, olay ->
            val b = ItemTarihceBinding.inflate(layoutInflater, baglama.panelTarihce, false)
            b.tvYil.text = olay.yil
            b.tvBaslik.text = olay.baslik
            b.tvMetin.text = olay.metin
            if (i == anit.tarihce.lastIndex) b.cizgi.visibility = View.INVISIBLE
            baglama.panelTarihce.addView(b.root)
        }

        baglama.tvMimari.text = anit.mimariMetin
        baglama.llOzellikler.removeAllViews()
        anit.mimariOzellikler.forEachIndexed { i, ozellik ->
            val b = ItemOzellikBinding.inflate(layoutInflater, baglama.llOzellikler, false)
            b.tvNo.text = String.format(Locale.ROOT, "%02d", i + 1)
            b.tvBaslik.text = ozellik.baslik
            b.tvMetin.text = ozellik.metin
            baglama.llOzellikler.addView(b.root)
        }
    }

    private fun bilgileriGoster() {
        baglama.llBilgiler.removeAllViews()
        anit.bilgiler.chunked(2).forEachIndexed { i, cift ->
            val satir = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                if (i > 0) setPadding(0, dp(10), 0, 0)
            }
            cift.forEachIndexed { j, bilgi ->
                val b = ItemBilgiBinding.inflate(layoutInflater, satir, false)
                b.tvEtiket.text = bilgi.etiket.uppercase(turkce)
                b.tvDeger.text = bilgi.deger
                if (j == 1) b.root.updateLayoutParams<LinearLayout.LayoutParams> { marginStart = dp(10) }
                satir.addView(b.root)
            }
            if (cift.size == 1) {
                satir.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(10) })
            }
            baglama.llBilgiler.addView(satir)
        }
    }

    private fun paragrafOlustur(metin: String) = TextView(this).apply {
        text = metin
        textSize = 16f
        setTextColor(ContextCompat.getColor(this@DetayActivity, R.color.murekkep))
        setLineSpacing(0f, 1.25f)
        setPadding(0, 0, 0, dp(14))
    }

    private fun sekmeleriKur() {
        listOf(R.string.sekme_genel, R.string.sekme_tarihce, R.string.sekme_mimari).forEach {
            baglama.tabLayout.addTab(baglama.tabLayout.newTab().setText(it))
        }
        baglama.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(sekme: TabLayout.Tab) {
                paneliGoster(sekme.position)
                baglama.root.post { baglama.root.smoothScrollTo(0, baglama.tabLayout.top) }
            }
            override fun onTabUnselected(sekme: TabLayout.Tab) {}
            override fun onTabReselected(sekme: TabLayout.Tab) {}
        })
        paneliGoster(0)
    }

    private fun paneliGoster(konum: Int) {
        baglama.panelGenel.visibility = if (konum == 0) View.VISIBLE else View.GONE
        baglama.panelTarihce.visibility = if (konum == 1) View.VISIBLE else View.GONE
        baglama.panelMimari.visibility = if (konum == 2) View.VISIBLE else View.GONE
    }

    private fun haritadaAc() {
        val konum = "${anit.enlem},${anit.boylam}"
        val harita = Intent(Intent.ACTION_VIEW, "geo:$konum?q=$konum(${anit.ad})".toUri())
        try {
            startActivity(harita)
        } catch (e: ActivityNotFoundException) {
            startActivity(Intent(Intent.ACTION_VIEW, "https://www.google.com/maps/search/?api=1&query=$konum".toUri()))
        }
    }

    override fun onInit(durum: Int) {
        if (durum != TextToSpeech.SUCCESS) return
        val sonuc = konusucu?.setLanguage(turkce)
        sesHazir = sonuc != TextToSpeech.LANG_MISSING_DATA && sonuc != TextToSpeech.LANG_NOT_SUPPORTED
        konusucu?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {}
            override fun onDone(id: String?) = runOnUiThread { baglama.btnSesli.setText(R.string.sesli_dinle) }
            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {}
        })
    }

    private fun sesliOku() {
        val k = konusucu
        if (!sesHazir || k == null) {
            Toast.makeText(this, R.string.ses_yok, Toast.LENGTH_SHORT).show()
            return
        }
        if (k.isSpeaking) {
            k.stop()
            baglama.btnSesli.setText(R.string.sesli_dinle)
            return
        }
        val metin = (listOf(anit.ad + ".", anit.ozet) + anit.genel).joinToString(" ")
        k.speak(metin, TextToSpeech.QUEUE_FLUSH, null, "anit")
        baglama.btnSesli.setText(R.string.durdur)
    }

    override fun onDestroy() {
        konusucu?.stop()
        konusucu?.shutdown()
        super.onDestroy()
    }

    private fun dp(deger: Int) = (deger * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_KOD = "kod"
        const val EXTRA_FOTO = "foto"
    }
}