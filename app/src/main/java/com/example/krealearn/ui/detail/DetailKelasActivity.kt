package com.example.krealearn.ui.detail

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.DataKreator
import com.example.krealearn.data.KreaDatabase
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.data.entity.FavoritEntity
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.ActivityDetailKelasBinding
import com.example.krealearn.ui.materi.PemutarMateriActivity
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class DetailKelasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailKelasBinding
    private lateinit var db: KreaDatabase
    private lateinit var kelas: Kelas
    private var isFavorit = false
    private var sudahTerdaftar = false
    private var email = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailKelasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Kelas"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        db = KreaDatabase.getInstance(this)
        email = getSharedPreferences("user_pref", MODE_PRIVATE).getString("email", "") ?: ""

        // Ambil data kelas dari id yang dikirim lewat Intent
        val kelasId = intent.getIntExtra("KELAS_ID", 0)
        val hasil = DataKelas.cariById(kelasId)
        if (hasil == null) {
            finish()
            return
        }
        kelas = hasil
        tampilkanData()

        // Tab Tentang / Kurikulum / Ulasan
        binding.vpDetail.adapter = DetailTabsAdapter(this)
        TabLayoutMediator(binding.tabDetail, binding.vpDetail) { tab, position ->
            when (position) {
                0 -> tab.text = "Tentang"
                1 -> tab.text = "Kurikulum"
                2 -> tab.text = "Ulasan (${kelas.jumlahUlasan})"
            }
        }.attach()

        binding.btnPutar.setOnClickListener {
            Toast.makeText(this, "Memutar cuplikan gratis 4 menit...", Toast.LENGTH_SHORT).show()
        }

        binding.btnProfilKreator.setOnClickListener {
            val kreator = DataKreator.cariByNama(kelas.kreator)
            AlertDialog.Builder(this)
                .setTitle(kelas.kreator)
                .setMessage("${kreator?.keahlian} • ${kreator?.kota}\n\n${kreator?.bio}")
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.btnFavoritDetail.setOnClickListener { ubahFavorit() }
        binding.btnDaftar.setOnClickListener { prosesDaftar() }
    }

    override fun onResume() {
        super.onResume()
        muatStatusFavorit()
        cekTerdaftar()
    }

    private fun tampilkanData() {
        binding.tvKategori.text = kelas.kategori
        binding.tvLevel.text = "Tingkat ${kelas.level}"
        binding.tvJudul.text = kelas.judul
        binding.tvRating.text = "${kelas.rating} (${kelas.jumlahUlasan} ulasan)"
        binding.tvMurid.text = "${kelas.jumlahMurid} murid"
        binding.tvAkses.text = "Akses Selamanya • ${kelas.durasi}"
        binding.tvHarga.text = kelas.harga
        Glide.with(this).load(kelas.gambar).into(binding.imgHeader)

        if (kelas.hargaCoret.isEmpty()) {
            binding.layoutDiskon.visibility = View.GONE
        } else {
            binding.tvHargaCoret.text = kelas.hargaCoret
            binding.tvHargaCoret.paintFlags = binding.tvHargaCoret.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            binding.tvDiskon.text = kelas.diskon
        }

        val kreator = DataKreator.cariByNama(kelas.kreator)
        binding.tvNamaKreator.text = kelas.kreator
        if (kreator != null) {
            binding.tvKeahlianKreator.text = "${kreator.keahlian} • ${kreator.kota}"
            binding.tvBioKreator.text = kreator.bio
            Glide.with(this).load(kreator.foto).into(binding.imgKreator)
        }
    }

    // Cek ke Supabase apakah pengguna sudah terdaftar di kelas ini
    private fun cekTerdaftar() {
        lifecycleScope.launch {
            try {
                val daftar = RetrofitClient.service.getProgres(RetrofitClient.API_KEY, "eq.$email")
                sudahTerdaftar = daftar.any { it.kelasId == kelas.id }
                binding.btnDaftar.text = if (sudahTerdaftar) "Lanjut Belajar" else "Daftar Sekarang"
            } catch (e: Exception) {
                // dibiarkan, tombol tetap "Daftar Sekarang"
            }
        }
    }

    private fun prosesDaftar() {
        if (sudahTerdaftar) {
            bukaPemutar()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Daftar Kelas")
            .setMessage("Daftar kelas \"${kelas.judul}\" seharga ${kelas.harga}?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Daftar") { _, _ ->
                lifecycleScope.launch {
                    try {
                        // POST progres baru (modul selesai = 0)
                        val body = mapOf(
                            "email" to email,
                            "kelas_id" to kelas.id.toString(),
                            "modul_selesai" to "0"
                        )
                        val response = RetrofitClient.service.addProgres(RetrofitClient.API_KEY, body)
                        if (response.isSuccessful) {
                            sudahTerdaftar = true
                            binding.btnDaftar.text = "Lanjut Belajar"
                            Snackbar.make(binding.root, "Berhasil terdaftar! 🎉", Snackbar.LENGTH_LONG)
                                .setAction("MULAI") { bukaPemutar() }
                                .show()
                        } else {
                            Toast.makeText(this@DetailKelasActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@DetailKelasActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    private fun bukaPemutar() {
        val intent = Intent(this, PemutarMateriActivity::class.java)
        intent.putExtra("KELAS_ID", kelas.id)
        startActivity(intent)
    }

    // ===== Favorit (Room) =====
    private fun muatStatusFavorit() {
        lifecycleScope.launch {
            isFavorit = db.favoritDao().semuaId().contains(kelas.id)
            perbaruiIkon()
        }
    }

    private fun ubahFavorit() {
        lifecycleScope.launch {
            if (isFavorit) {
                db.favoritDao().hapus(kelas.id)
            } else {
                db.favoritDao().tambah(FavoritEntity(kelas.id))
            }
            isFavorit = !isFavorit
            perbaruiIkon()
        }
    }

    private fun perbaruiIkon() {
        if (isFavorit) {
            binding.btnFavoritDetail.setImageResource(R.drawable.ic_favorit_isi)
        } else {
            binding.btnFavoritDetail.setImageResource(R.drawable.ic_favorit_kosong)
        }
    }

    // ===== Menu toolbar: Bagikan =====
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_bagikan -> {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/plain"
                intent.putExtra(
                    Intent.EXTRA_TEXT,
                    "Yuk belajar \"${kelas.judul}\" bareng ${kelas.kreator} di KreaLearn! 🎨"
                )
                startActivity(Intent.createChooser(intent, "Bagikan kelas"))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
