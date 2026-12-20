package com.example.krealearn.ui.favorit

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.KreaDatabase
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.ActivityFavoritBinding
import com.example.krealearn.ui.common.KelasGridAdapter
import com.example.krealearn.ui.detail.DetailKelasActivity
import kotlinx.coroutines.launch

class FavoritActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritBinding
    private lateinit var db: KreaDatabase
    private lateinit var adapter: KelasGridAdapter
    private val daftarFavorit = mutableListOf<Kelas>()
    private val favoritIds = mutableSetOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFavoritBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kelas Favorit"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        db = KreaDatabase.getInstance(this)
        adapter = KelasGridAdapter(
            daftarFavorit,
            favoritIds,
            onItemClick = { kelas ->
                val intent = Intent(this, DetailKelasActivity::class.java)
                intent.putExtra("KELAS_ID", kelas.id)
                startActivity(intent)
            },
            onFavoritClick = { kelas -> hapusFavorit(kelas) }
        )
        binding.rvFavorit.layoutManager = GridLayoutManager(this, 2)
        binding.rvFavorit.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        muatFavorit()
    }

    // Ambil id favorit dari Room, lalu cocokkan dengan DataKelas
    private fun muatFavorit() {
        lifecycleScope.launch {
            val ids = db.favoritDao().semuaId()
            favoritIds.clear()
            favoritIds.addAll(ids)
            daftarFavorit.clear()
            daftarFavorit.addAll(DataKelas.semua.filter { ids.contains(it.id) })
            adapter.notifyDataSetChanged()
            if (daftarFavorit.isEmpty()) {
                binding.layoutKosong.visibility = View.VISIBLE
            } else {
                binding.layoutKosong.visibility = View.GONE
            }
        }
    }

    private fun hapusFavorit(kelas: Kelas) {
        lifecycleScope.launch {
            db.favoritDao().hapus(kelas.id)
            muatFavorit()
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
