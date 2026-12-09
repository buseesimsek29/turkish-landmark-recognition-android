package com.buse.anitrehberi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.buse.anitrehberi.databinding.ItemAnitBinding
import com.buse.anitrehberi.veri.Anit
import com.buse.anitrehberi.veri.AnitDeposu

class AnitAdapter(
    private val anitlar: List<Anit>,
    private val tiklandi: (Anit) -> Unit
) : RecyclerView.Adapter<AnitAdapter.Tutucu>() {

    class Tutucu(val baglama: ItemAnitBinding) : RecyclerView.ViewHolder(baglama.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Tutucu =
        Tutucu(ItemAnitBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = anitlar.size

    override fun onBindViewHolder(tutucu: Tutucu, konum: Int) {
        val anit = anitlar[konum]
        val b = tutucu.baglama
        b.tvAd.text = anit.ad
        b.tvAlt.text = b.root.context.getString(R.string.sehir_donem, anit.sehir, anit.donem)
        b.ivKapak.setImageBitmap(AnitDeposu.kapakFotografi(b.root.context, anit.kod))
        b.root.setOnClickListener { tiklandi(anit) }
    }
}