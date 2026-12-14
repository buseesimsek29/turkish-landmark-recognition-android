package com.buse.anitrehberi

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.buse.anitrehberi.databinding.ItemKayitBinding
import com.buse.anitrehberi.veri.AnitDeposu
import com.buse.anitrehberi.veri.Kayit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KayitAdapter(
    private val tikla: (Kayit) -> Unit,
    private val uzunBas: (Kayit) -> Unit
) : ListAdapter<Kayit, KayitAdapter.Tutucu>(Fark) {

    private val tarihBicimi = SimpleDateFormat("d MMMM yyyy, HH:mm", Locale.forLanguageTag("tr-TR"))

    class Tutucu(val baglama: ItemKayitBinding) : RecyclerView.ViewHolder(baglama.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Tutucu(ItemKayitBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(tutucu: Tutucu, konum: Int) {
        val kayit = getItem(konum)
        val b = tutucu.baglama
        val context = b.root.context
        val anit = kayit.anitKodu?.let { AnitDeposu.anit(context, it) }

        val secenek = BitmapFactory.Options().apply { inSampleSize = 4 }
        b.ivFoto.setImageBitmap(BitmapFactory.decodeFile(kayit.fotoYolu, secenek))
        b.tvAd.text = anit?.ad ?: context.getString(R.string.taninamadi_kayit)
        b.tvTarih.text = tarihBicimi.format(Date(kayit.zaman))

        if (anit != null) {
            b.tvRozet.text = context.getString(R.string.eslesme_sayisi, kayit.inlier)
            b.tvRozet.setBackgroundResource(R.drawable.arka_rozet_iyi)
            b.tvRozet.setTextColor(ContextCompat.getColor(context, R.color.vurgu))
        } else {
            b.tvRozet.setText(R.string.anit_bulunamadi)
            b.tvRozet.setBackgroundResource(R.drawable.arka_rozet_uyari)
            b.tvRozet.setTextColor(ContextCompat.getColor(context, R.color.uyari))
        }

        b.root.setOnClickListener { tikla(kayit) }
        b.root.setOnLongClickListener {
            uzunBas(kayit)
            true
        }
    }

    object Fark : DiffUtil.ItemCallback<Kayit>() {
        override fun areItemsTheSame(eski: Kayit, yeni: Kayit) = eski.id == yeni.id
        override fun areContentsTheSame(eski: Kayit, yeni: Kayit) = eski == yeni
    }
}