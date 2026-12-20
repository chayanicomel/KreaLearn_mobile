package com.example.krealearn.ui.common

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.model.Kreator
import com.example.krealearn.databinding.ItemKreatorBinding

// gayaBeranda = true  -> tampilan "Kreator Lokal Pilihan" (Beranda)
// gayaBeranda = false -> tampilan "Kreator Populer Minggu Ini" (Jelajah)
class KreatorAdapter(
    private val daftar: List<Kreator>,
    private val gayaBeranda: Boolean = true
) : RecyclerView.Adapter<KreatorAdapter.KreatorViewHolder>() {

    // Menyimpan nama kreator yang sudah diikuti
    private val diikuti = mutableSetOf<String>()

    // Warna latar tombol & bingkai foto bergantian (sesuai design)
    private val warnaLatar = listOf(R.color.mint_soft, R.color.yellow_soft, R.color.lavender_soft)
    private val warnaBingkai = listOf(R.color.mint_soft, R.color.yellow_primary, R.color.lavender_soft)
    private val warnaTeks = listOf(R.color.green_deep, R.color.text_primary, R.color.purple_dark)

    init {
        if (!gayaBeranda) diikuti.add("Bimo Crafty") // contoh sudah diikuti
    }

    class KreatorViewHolder(val binding: ItemKreatorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KreatorViewHolder {
        val binding = ItemKreatorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KreatorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KreatorViewHolder, position: Int) {
        val kreator = daftar[position]
        val context = holder.itemView.context
        val urutan = position % 3
        with(holder.binding) {
            Glide.with(context).load(kreator.foto).into(imgKreator)
            cardFoto.strokeColor = ContextCompat.getColor(context, warnaBingkai[urutan])

            if (gayaBeranda) {
                // Nama singkat + "keahlian - kota", tombol warna pastel
                tvNamaKreator.text = kreator.nama.split(" ").take(2).joinToString(" ")
                tvKeahlian.text = "${kreator.keahlian} - ${kreator.kota}"
                imgLencana.setBackgroundResource(R.drawable.bg_lencana_cek)
                imgLencana.setImageResource(R.drawable.ic_cek)
                imgLencana.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.white))

                btnIkutiKreator.text = if (diikuti.contains(kreator.nama)) "✓ Diikuti" else "Ikuti"
                btnIkutiKreator.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(context, warnaLatar[urutan]))
                btnIkutiKreator.setTextColor(ContextCompat.getColor(context, warnaTeks[urutan]))
            } else {
                // Nama lengkap + keahlian, tombol hijau tua / mint
                tvNamaKreator.text = kreator.nama
                tvKeahlian.text = kreator.keahlian
                imgLencana.setBackgroundResource(R.drawable.bg_lencana_kuning)
                imgLencana.setImageResource(R.drawable.ic_sertifikat)
                imgLencana.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_primary))

                if (diikuti.contains(kreator.nama)) {
                    btnIkutiKreator.text = "✓ Mengikuti"
                    btnIkutiKreator.backgroundTintList =
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.mint_soft))
                    btnIkutiKreator.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                } else {
                    btnIkutiKreator.text = "+ Ikuti"
                    btnIkutiKreator.backgroundTintList =
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.green_deep))
                    btnIkutiKreator.setTextColor(ContextCompat.getColor(context, R.color.white))
                }
            }

            btnIkutiKreator.setOnClickListener {
                if (diikuti.contains(kreator.nama)) {
                    diikuti.remove(kreator.nama)
                } else {
                    diikuti.add(kreator.nama)
                    Toast.makeText(context, "Kamu mengikuti ${kreator.nama}", Toast.LENGTH_SHORT).show()
                }
                notifyDataSetChanged()
            }
        }
    }

    override fun getItemCount(): Int = daftar.size
}
