package com.example.krealearn.ui.cari

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.KreaDatabase
import com.example.krealearn.data.entity.FavoritEntity
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.ActivityCariKelasBinding
import com.example.krealearn.ui.common.KelasGridAdapter
import com.example.krealearn.ui.detail.DetailKelasActivity
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class CariKelasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCariKelasBinding
    private lateinit var db: KreaDatabase
    private lateinit var adapter: KelasGridAdapter
    private val daftarTampil = mutableListOf<Kelas>()
    private val favoritIds = mutableSetOf<Int>()
    private var kategoriDipilih = "Semua"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCariKelasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = KreaDatabase.getInstance(this)

        adapter = KelasGridAdapter(
            daftarTampil,
            favoritIds,
            onItemClick = { kelas ->
                val intent = Intent(this, DetailKelasActivity::class.java)
                intent.putExtra("KELAS_ID", kelas.id)
                startActivity(intent)
            },
            onFavoritClick = { kelas -> ubahFavorit(kelas) }
        )
        binding.rvHasil.layoutManager = GridLayoutManager(this, 2)
        binding.rvHasil.adapter = adapter

        // Kategori bisa dikirim dari halaman Jelajah
        kategoriDipilih = intent.getStringExtra("KATEGORI") ?: "Semua"
        for (i in 0 until binding.chipGroupKategori.childCount) {
            val chip = binding.chipGroupKategori.getChildAt(i) as Chip
            if (chip.text.toString() == kategoriDipilih) {
                chip.isChecked = true
            }
        }

        binding.chipGroupKategori.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull()
            if (selectedChipId != null) {
                val chip = group.findViewById<Chip>(selectedChipId)
                kategoriDipilih = chip.text.toString()
                filterKelas()
            }
        }

        // Pencarian berjalan setiap isi kolom berubah
        binding.etCari.doOnTextChanged { _, _, _, _ -> filterKelas() }

        binding.btnKembali.setOnClickListener { finish() }

        binding.btnReset.setOnClickListener {
            binding.etCari.setText("")
            binding.chipSemua.isChecked = true
        }

        binding.btnMintaKelas.setOnClickListener {
            val kata = binding.etCari.text.toString().trim()
            AlertDialog.Builder(this)
                .setTitle("Permintaan Terkirim 💡")
                .setMessage("Terima kasih! Permintaan kelas \"$kata\" sudah kami teruskan ke tim kurasi KreaLearn.")
                .setPositiveButton("OK", null)
                .show()
        }

        // Klik topik populer -> isi kolom cari
        binding.chipCari1.setOnClickListener { binding.etCari.setText(binding.chipCari1.text) }
        binding.chipCari2.setOnClickListener { binding.etCari.setText(binding.chipCari2.text) }
        binding.chipCari3.setOnClickListener { binding.etCari.setText(binding.chipCari3.text) }
        binding.chipCari4.setOnClickListener { binding.etCari.setText(binding.chipCari4.text) }

        filterKelas()
    }

    override fun onResume() {
        super.onResume()
        muatFavorit()
    }

    private fun filterKelas() {
        val kunci = binding.etCari.text.toString().trim().lowercase()
        daftarTampil.clear()
        daftarTampil.addAll(
            DataKelas.semua.filter {
                val cocokKata = it.judul.lowercase().contains(kunci) ||
                        it.kategori.lowercase().contains(kunci) ||
                        it.kreator.lowercase().contains(kunci)
                val cocokKategori = kategoriDipilih == "Semua" || it.kategori == kategoriDipilih
                cocokKata && cocokKategori
            }
        )
        adapter.notifyDataSetChanged()
        binding.tvJumlahHasil.text = "${daftarTampil.size} kelas ditemukan"

        // Tampilkan halaman kosong kalau tidak ada hasil
        if (daftarTampil.isEmpty()) {
            binding.rvHasil.visibility = View.GONE
            binding.layoutKosong.visibility = View.VISIBLE
            binding.tvPesanKosong.text =
                "Kami tidak menemukan kelas untuk \"$kunci\". Coba kata kunci lain atau intip topik seru di bawah."
        } else {
            binding.rvHasil.visibility = View.VISIBLE
            binding.layoutKosong.visibility = View.GONE
        }
    }

    private fun muatFavorit() {
        lifecycleScope.launch {
            val ids = db.favoritDao().semuaId()
            favoritIds.clear()
            favoritIds.addAll(ids)
            adapter.notifyDataSetChanged()
        }
    }

    private fun ubahFavorit(kelas: Kelas) {
        lifecycleScope.launch {
            if (favoritIds.contains(kelas.id)) {
                db.favoritDao().hapus(kelas.id)
                favoritIds.remove(kelas.id)
            } else {
                db.favoritDao().tambah(FavoritEntity(kelas.id))
                favoritIds.add(kelas.id)
            }
            adapter.notifyDataSetChanged()
        }
    }
}
