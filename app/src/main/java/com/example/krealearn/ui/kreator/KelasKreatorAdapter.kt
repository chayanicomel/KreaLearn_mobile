package com.example.krealearn.ui.kreator

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.krealearn.R
import com.example.krealearn.data.model.KelasKreator
import com.example.krealearn.databinding.ItemKelasKreatorBinding

// Adapter daftar kelas buatan kreator (data dari Supabase)
// Edit  : tombol "Kelola Modul" / "Lanjutkan Edit Modul"
// Hapus : tekan lama kartu kelas
class KelasKreatorAdapter(
    private val onEdit: (KelasKreator) -> Unit,
    private val onDelete: (KelasKreator) -> Unit
) : RecyclerView.Adapter<KelasKreatorAdapter.KelasViewHolder>() {

    private val items = mutableListOf<KelasKreator>()

    class KelasViewHolder(val binding: ItemKelasKreatorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KelasViewHolder {
        val binding = ItemKelasKreatorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KelasViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KelasViewHolder, position: Int) {
        val kelas = items[position]
        val context = holder.itemView.context
        val jumlahModul = kelas.modul.split("\n").filter { it.isNotBlank() }.size

        holder.binding.tvJudul.text = kelas.judul
        holder.binding.tvJumlahModul.text = "$jumlahModul Modul"
        holder.binding.tvHarga.text = "Rp ${kelas.harga}"
        holder.binding.imgKategori.setImageResource(sampulKategori(kelas.kategori))

        if (kelas.status == "Aktif") {
            holder.binding.tvStatus.text = "● Aktif & Terverifikasi"
            holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.green_deep))
            holder.binding.tvKeterangan.text = "0 Murid"
            holder.binding.tvHarga.visibility = View.VISIBLE
            holder.binding.layoutAktif.visibility = View.VISIBLE
            holder.binding.btnLanjutEdit.visibility = View.GONE
        } else {
            holder.binding.tvStatus.text = "● Draf Review Kurasi"
            holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.yellow_tua))
            holder.binding.tvKeterangan.text = "Menunggu Review Tim Krea"
            holder.binding.tvHarga.visibility = View.GONE
            holder.binding.layoutAktif.visibility = View.GONE
            holder.binding.btnLanjutEdit.visibility = View.VISIBLE
        }

        holder.binding.btnKelolaModul.setOnClickListener { onEdit(kelas) }
        holder.binding.btnLanjutEdit.setOnClickListener { onEdit(kelas) }
        holder.binding.btnUlasan.setOnClickListener {
            Toast.makeText(context, "Belum ada ulasan untuk kelas ini", Toast.LENGTH_SHORT).show()
        }
        holder.binding.cardKelas.setOnLongClickListener {
            onDelete(kelas)
            true
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateKelas(newKelas: List<KelasKreator>) {
        items.clear()
        items.addAll(newKelas)
        notifyDataSetChanged()
    }

    // Sampul contoh sesuai kategori kelas
    private fun sampulKategori(kategori: String): Int {
        return when (kategori) {
            "Kriya & Rajut" -> R.drawable.sampul_macrame
            "Keramik & Tembikar" -> R.drawable.sampul_mug
            "Videografi" -> R.drawable.sampul_video
            "Kuliner" -> R.drawable.sampul_roti
            "Musik" -> R.drawable.sampul_musik
            "Lettering" -> R.drawable.sampul_brush
            else -> R.drawable.sampul_poster
        }
    }
}
