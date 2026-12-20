package com.example.krealearn.ui.materi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.krealearn.R
import com.example.krealearn.databinding.ItemModulBinding

// Daftar modul di halaman Pemutar Materi
class ModulAdapter(
    private val judulModul: List<String>,
    private val durasiModul: List<Int>,
    private val onModulClick: (Int) -> Unit
) : RecyclerView.Adapter<ModulAdapter.ModulViewHolder>() {

    var modulSelesai = 0   // jumlah modul yang sudah selesai
    var modulAktif = 0     // index modul yang sedang diputar

    class ModulViewHolder(val binding: ItemModulBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ModulViewHolder {
        val binding = ItemModulBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ModulViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ModulViewHolder, position: Int) {
        val context = holder.itemView.context
        with(holder.binding) {
            tvJudulModul.text = judulModul[position]

            if (position == modulAktif) {
                // Modul yang sedang diputar
                layoutModul.setBackgroundResource(R.drawable.bg_kotak_mint)
                imgStatus.setBackgroundResource(R.drawable.bg_lingkaran_hijau)
                imgStatus.setImageResource(R.drawable.ic_play)
                imgStatus.imageTintList = ContextCompat.getColorStateList(context, android.R.color.white)
                tvInfoModul.text = "${durasiModul[position]} Menit • Sedang Berjalan"
                tvStatus.text = "● Putar"
                tvStatus.setBackgroundResource(R.drawable.bg_pill_hijau)
                tvStatus.setTextColor(ContextCompat.getColor(context, android.R.color.white))
            } else if (position < modulSelesai) {
                // Modul yang sudah selesai
                layoutModul.setBackgroundResource(R.drawable.bg_kotak_putih)
                imgStatus.setBackgroundResource(R.drawable.bg_lingkaran_hijau)
                imgStatus.setImageResource(R.drawable.ic_cek)
                imgStatus.imageTintList = ContextCompat.getColorStateList(context, android.R.color.white)
                tvInfoModul.text = "${durasiModul[position]} Menit • Video Pembelajaran"
                tvStatus.text = "Selesai ✓"
                tvStatus.setBackgroundResource(R.drawable.bg_pill_mint)
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.green_deep))
            } else {
                // Modul yang masih terkunci
                layoutModul.setBackgroundResource(R.drawable.bg_kotak_biru)
                imgStatus.setBackgroundResource(R.drawable.bg_lingkaran_biru)
                imgStatus.setImageResource(R.drawable.ic_kunci)
                imgStatus.imageTintList = ContextCompat.getColorStateList(context, R.color.text_secondary)
                tvInfoModul.text = "${durasiModul[position]} Menit • Menunggu Modul $position"
                tvStatus.text = "Terkunci"
                tvStatus.background = null
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            }

            root.setOnClickListener { onModulClick(position) }
        }
    }

    override fun getItemCount(): Int = judulModul.size
}
