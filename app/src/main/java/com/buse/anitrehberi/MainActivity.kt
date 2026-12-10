package com.buse.anitrehberi

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.buse.anitrehberi.databinding.ActivityMainBinding
import com.buse.anitrehberi.veri.AnitDeposu

class MainActivity : AppCompatActivity() {

    private lateinit var baglama: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            startActivity(android.content.Intent(this, DetayActivity::class.java).putExtra(DetayActivity.EXTRA_KOD, anit.kod))
        }

        baglama.btnKamera.setOnClickListener {
            Toast.makeText(this, R.string.yakinda, Toast.LENGTH_SHORT).show()
        }
        baglama.btnGaleri.setOnClickListener {
            Toast.makeText(this, R.string.yakinda, Toast.LENGTH_SHORT).show()
        }
    }
}