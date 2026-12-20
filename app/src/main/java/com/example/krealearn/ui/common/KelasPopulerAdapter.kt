package com.example.krealearn.ui.common

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.DataKreator
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.ItemKelasPopulerBinding

// Kartu kelas besar (Beranda - Kelas Populer)
class KelasPopulerAdapter(
    private val daftar: List<Kelas>,
    private val favoritIds: Set<Int>,
    private val onItemClick: (Kelas) -> Unit,
    private val onFavoritClick: (Kelas) -> Unit
) : RecyclerView.Adapter<KelasPopulerAdapter.KelasViewHolder>() {

    class KelasViewHolder(val binding: ItemKelasPopulerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KelasViewHolder {
        val binding = ItemKelasPopulerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KelasViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KelasViewHolder, position: Int) {
        val kelas = daftar[position]
        with(holder.binding) {
            tvKategori.text = kelas.kategori
            tvJumlahModul.text = "${kelas.kurikulum.size + 1} Modul" // + 1 kuis akhir
            tvRating.text = "${kelas.rating} (${kelas.jumlahUlasan})"
            tvDurasi.text = kelas.durasi
            tvJudul.text = kelas.judul
            tvHarga.text = kelas.harga

            val kreator = DataKreator.cariByNama(kelas.kreator)
            tvKreator.text = "${kelas.kreator} • ${kreator?.kota ?: kelas.kategori}"

            // Gambar dimuat dengan Glide
            Glide.with(holder.itemView.context).load(kelas.gambar).into(imgSampul)
            if (kreator != null) {
                Glide.with(holder.itemView.context).load(kreator.foto).into(imgKreator)
            }

            // Harga coret hanya untuk kelas yang sedang diskon
            if (kelas.hargaCoret.isEmpty()) {
                tvHargaCoret.text = "Sekali bayar"
            } else {
                tvHargaCoret.text = kelas.hargaCoret
                tvHargaCoret.paintFlags = tvHargaCoret.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            }

            // Ikon hati penuh jika kelas ini sudah difavoritkan
            if (favoritIds.contains(kelas.id)) {
                btnFavorit.setImageResource(R.drawable.ic_favorit_isi)
            } else {
                btnFavorit.setImageResource(R.drawable.ic_favorit_kosong)
            }

            root.setOnClickListener { onItemClick(kelas) }
            btnIkuti.setOnClickListener { onItemClick(kelas) }
            btnFavorit.setOnClickListener { onFavoritClick(kelas) }
        }
    }

    override fun getItemCount(): Int = daftar.size
}
