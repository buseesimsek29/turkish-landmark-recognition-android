package com.buse.anitrehberi

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.buse.anitrehberi.databinding.ActivityGecmisBinding
import com.buse.anitrehberi.veri.AnitVeritabani
import com.buse.anitrehberi.veri.GecmisDeposu
import com.buse.anitrehberi.veri.Kayit
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class GecmisActivity : AppCompatActivity() {

    private lateinit var baglama: ActivityGecmisBinding
    private lateinit var kayitAdapter: KayitAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        baglama = ActivityGecmisBinding.inflate(layoutInflater)
        setContentView(baglama.root)
        ViewCompat.setOnApplyWindowInsetsListener(baglama.root) { v, insets ->
            val sistem = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sistem.left, sistem.top, sistem.right, sistem.bottom)
            insets
        }

        kayitAdapter = KayitAdapter(
            tikla = { kaydiAc(it) },
            uzunBas = { kaydiSilSor(it) }
        )
        baglama.rvKayitlar.layoutManager = LinearLayoutManager(this)
        baglama.rvKayitlar.adapter = kayitAdapter

        baglama.btnGeri.setOnClickListener { finish() }
        baglama.btnTemizle.setOnClickListener { hepsiniSilSor() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                AnitVeritabani.getir(this@GecmisActivity).kayitDao().hepsi().collect { liste ->
                    kayitAdapter.submitList(liste)
                    baglama.tvBos.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
                    baglama.btnTemizle.isEnabled = liste.isNotEmpty()
                }
            }
        }
    }

    private fun kaydiAc(kayit: Kayit) {
        val kod = kayit.anitKodu ?: return
        startActivity(Intent(this, DetayActivity::class.java).putExtra(DetayActivity.EXTRA_KOD, kod))
    }

    private fun kaydiSilSor(kayit: Kayit) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.kaydi_sil_baslik)
            .setNegativeButton(R.string.vazgec, null)
            .setPositiveButton(R.string.sil) { _, _ ->
                lifecycleScope.launch { GecmisDeposu.sil(applicationContext, kayit) }
            }
            .show()
    }

    private fun hepsiniSilSor() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.hepsini_sil_baslik)
            .setMessage(R.string.hepsini_sil_metin)
            .setNegativeButton(R.string.vazgec, null)
            .setPositiveButton(R.string.sil) { _, _ ->
                lifecycleScope.launch { GecmisDeposu.hepsiniSil(applicationContext) }
            }
            .show()
    }
}