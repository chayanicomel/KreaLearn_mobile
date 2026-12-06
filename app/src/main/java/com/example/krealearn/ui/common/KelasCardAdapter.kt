package com.example.krealearn.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.ItemKelasCardBinding

class KelasCardAdapter(
    private val daftar: List<Kelas>,
    private val favoritIds: Set<Int>,
    private val onItemClick: (Kelas) -> Unit,
    private val onFavoritClick: (Kelas) -> Unit
) : RecyclerView.Adapter<KelasCardAdapter.KelasViewHolder>() {

    class KelasViewHolder(val binding: ItemKelasCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KelasViewHolder {
        val binding = ItemKelasCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KelasViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KelasViewHolder, position: Int) {
        val kelas = daftar[position]
        with(holder.binding) {
            tvKategori.text = kelas.kategori
            tvJudul.text = kelas.judul
            tvKreator.text = kelas.kreator
            tvRating.text = "★ ${kelas.rating} (${kelas.jumlahUlasan})"
            tvHarga.text = kelas.harga

            Glide.with(holder.itemView.context)
                .load(kelas.gambarUrl)
                .into(imgKelas)

            // Ikon hati penuh jika kelas ini sudah difavoritkan
            if (favoritIds.contains(kelas.id)) {
                btnFavorit.setImageResource(R.drawable.ic_favorit_isi)
            } else {
                btnFavorit.setImageResource(R.drawable.ic_favorit_kosong)
            }

            root.setOnClickListener { onItemClick(kelas) }
            btnFavorit.setOnClickListener { onFavoritClick(kelas) }
        }
    }

    override fun getItemCount(): Int = daftar.size
}