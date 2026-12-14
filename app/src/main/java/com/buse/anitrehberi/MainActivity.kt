package com.buse.anitrehberi

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.buse.anitrehberi.databinding.ActivityMainBinding
import com.buse.anitrehberi.tanima.Tanima
import com.buse.anitrehberi.veri.AnitDeposu
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var baglama: ActivityMainBinding
    private var kameraUri: Uri? = null

    private val galeriSecici = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) sonucuAc(uri)
    }

    private val kameraCekici = registerForActivityResult(ActivityResultContracts.TakePicture()) { basarili ->
        val uri = kameraUri
        if (basarili && uri != null) sonucuAc(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val acilis = installSplashScreen()
        super.onCreate(savedInstanceState)
        val baslangic = SystemClock.uptimeMillis()
        acilis.setKeepOnScreenCondition { SystemClock.uptimeMillis() - baslangic < 900 }
        Thread { runCatching { Tanima.onYukle(applicationContext) } }.start()

        enableEdgeToEdge()
        baglama = ActivityMainBinding.inflate(layoutInflater)
        setContentView(baglama.root)
        ViewCompat.setOnApplyWindowInsetsListener(baglama.root) { v, insets ->
            val sistem = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sistem.left, sistem.top, sistem.right, sistem.bottom)
            insets
        }

        baglama.rvAnitlar.layoutManager = GridLayoutManager(this, 2)
        baglama.rvAnitlar.adapter = AnitAdapter(AnitDeposu.tumAnitlar(this)) { anit ->
            startActivity(Intent(this, DetayActivity::class.java).putExtra(DetayActivity.EXTRA_KOD, anit.kod))
        }

        baglama.btnKamera.setOnClickListener { kamerayiAc() }
        baglama.btnGaleri.setOnClickListener {
            galeriSecici.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        baglama.btnGecmis.setOnClickListener {
            startActivity(Intent(this, GecmisActivity::class.java))
        }
    }

    private fun kamerayiAc() {
        val klasor = File(cacheDir, "fotograflar").apply { mkdirs() }
        val dosya = File(klasor, "cekim_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.dosyalar", dosya)
        kameraUri = uri
        try {
            kameraCekici.launch(uri)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.kamera_yok, Toast.LENGTH_SHORT).show()
        }
    }

    private fun sonucuAc(uri: Uri) {
        startActivity(
            Intent(this, DetayActivity::class.java)
                .putExtra(DetayActivity.EXTRA_FOTO, uri.toString())
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        )
    }
}