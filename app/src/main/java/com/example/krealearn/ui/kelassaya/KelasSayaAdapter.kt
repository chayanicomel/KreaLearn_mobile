package com.example.krealearn.ui.kelassaya

import android.content.Context
import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.DataKelasSaya
import com.example.krealearn.data.DataKreator
import com.example.krealearn.data.model.Progres
import com.example.krealearn.databinding.ItemKelasSayaBinding

// Adapter ListView custom untuk daftar Kelas Saya
class KelasSayaAdapter(
    context: Context,
    private val daftar: List<Progres>,
    private val onLanjut: (Progres) -> Unit,
    private val onSertifikat: (Progres) -> Unit
) : ArrayAdapter<Progres>(context, 0, daftar) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = ItemKelasSayaBinding.inflate(LayoutInflater.from(context), parent, false)
        val progres = daftar[position]
        val kelas = DataKelas.cariById(progres.kelasId) ?: return binding.root

        val total = kelas.kurikulum.size
        val persen = DataKelasSaya.persen(progres)
        val kreator = DataKreator.cariByNama(kelas.kreator)

        Glide.with(context).load(kelas.gambar).into(binding.imgSampul)
        binding.tvKategori.text = kelas.kategori
        binding.tvJudul.text = kelas.judul
        binding.tvKreator.text = "${kelas.kreator.split(" ").take(2).joinToString(" ")} • ${kreator?.kota ?: ""}"
        binding.tvPersen.text = "$persen%"

        if (DataKelasSaya.sudahSelesai(progres)) {
            // Kelas selesai: progres hijau + tombol Lihat Sertifikat
            binding.tvModul.text = "Modul Selesai ($total/$total)"
            binding.tvModul.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_cek_lingkaran, 0, 0, 0)
            binding.tvModul.compoundDrawablePadding = 12
            binding.tvModul.compoundDrawableTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, R.color.green_deep))
            binding.progressKuning.visibility = View.GONE
            binding.progressHijau.visibility = View.VISIBLE
            binding.tvKeterangan.text = "Selesai • Sertifikat siap"
            binding.tvKeterangan.setCompoundDrawablesRelativeWithIntrinsicBounds(
                R.drawable.ic_cek_lingkaran, 0, 0, 0
            )
            binding.btnLanjutBelajar.visibility = View.GONE
            binding.btnLihatSertifikat.visibility = View.VISIBLE
            binding.btnLihatSertifikat.setOnClickListener { onSertifikat(progres) }
        } else {
            // Kelas sedang dipelajari: progres kuning + sisa waktu + Lanjut Belajar
            val sisaMenit = kelas.durasiModul.drop(progres.modulSelesai).sum()
            binding.tvModul.text = "Modul ${progres.modulSelesai}/$total"
            binding.progressKuning.progress = persen
            binding.tvKeterangan.text = "Sisa $sisaMenit Menit"
            binding.btnLanjutBelajar.setOnClickListener { onLanjut(progres) }
        }
        return binding.root
    }
}
