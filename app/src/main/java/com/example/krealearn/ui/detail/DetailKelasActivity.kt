package com.example.krealearn.ui.detail

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.KreaDatabase
import com.example.krealearn.data.entity.FavoritEntity
import com.example.krealearn.databinding.ActivityDetailKelasBinding
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class DetailKelasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailKelasBinding
    private lateinit var db: KreaDatabase
    private var isFavorit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailKelasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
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

        val kelasId = intent.getIntExtra("KELAS_ID", 0)
        val kelas = DataKelas.cariById(kelasId)
        if (kelas == null) {
            finish()
            return
        }

        binding.tvJudulDetail.text = kelas.judul
        binding.tvKreatorDetail.text = "${kelas.kreator} • ${kelas.kategori}"
        binding.tvRatingDetail.text =
            "★ ${kelas.rating} (${kelas.jumlahUlasan} ulasan) • ${kelas.durasi}"
        binding.tvHargaDetail.text = kelas.harga
        Glide.with(this).load(kelas.gambarUrl).into(binding.imgHeader)

        binding.viewPager.adapter = DetailTabsAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Tentang"
                1 -> tab.text = "Kurikulum"
                2 -> tab.text = "Ulasan"
            }
        }.attach()

        binding.btnDaftar.setOnClickListener {
            Snackbar.make(
                binding.root,
                "Kamu terdaftar di kelas ${kelas.judul}",
                Snackbar.LENGTH_LONG
            ).show()
        }

        binding.btnFavoritDetail.setOnClickListener { ubahFavorit(kelas.id) }
        muatStatusFavorit(kelas.id)
    }

    private fun muatStatusFavorit(kelasId: Int) {
        lifecycleScope.launch {
            isFavorit = db.favoritDao().semuaId().contains(kelasId)
            perbaruiIkon()
        }
    }

    private fun ubahFavorit(kelasId: Int) {
        lifecycleScope.launch {
            if (isFavorit) {
                db.favoritDao().hapus(kelasId)
            } else {
                db.favoritDao().tambah(FavoritEntity(kelasId))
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

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}