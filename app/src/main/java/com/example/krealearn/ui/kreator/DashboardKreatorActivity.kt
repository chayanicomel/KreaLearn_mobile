package com.example.krealearn.ui.kreator

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.krealearn.R
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.data.model.KelasKreator
import com.example.krealearn.databinding.ActivityDashboardKreatorBinding
import kotlinx.coroutines.launch

class DashboardKreatorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardKreatorBinding
    private lateinit var adapter: KelasKreatorAdapter
    private var email = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDashboardKreatorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Dashboard Kreator"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        email = getSharedPreferences("user_pref", MODE_PRIVATE).getString("email", "") ?: ""

        adapter = KelasKreatorAdapter(
            onEdit = { kelas -> openForm(kelas) },
            onDelete = { kelas -> confirmDelete(kelas) }
        )
        binding.rvKelasKreator.layoutManager = LinearLayoutManager(this)
        binding.rvKelasKreator.adapter = adapter

        // Tombol "Buat Kelas Baru" membuka form kosong
        binding.btnBuatKelas.setOnClickListener { openForm() }

        binding.btnTarik.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tarik Saldo Kreator")
                .setMessage("Saldo Rp 14.850.000 akan dikirim ke rekening terdaftar dalam 1-2 hari kerja.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Tarik") { _, _ ->
                    Toast.makeText(this, "Permintaan penarikan dikirim", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
        binding.btnDiskusi.setOnClickListener {
            Toast.makeText(this, "12 diskusi baru menunggu balasanmu", Toast.LENGTH_SHORT).show()
        }
        binding.btnStatistik.setOnClickListener {
            Toast.makeText(this, "Analisis statistik segera hadir", Toast.LENGTH_SHORT).show()
        }
        binding.btnBalasUlasan.setOnClickListener {
            Toast.makeText(this, "Balasan terkirim. Terima kasih! 🙏", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadKelas()
    }

    private fun openForm(kelas: KelasKreator? = null) {
        val intent = Intent(this, FormKelasActivity::class.java)
        if (kelas != null) {
            intent.putExtra("id", kelas.id)
            intent.putExtra("judul", kelas.judul)
            intent.putExtra("kategori", kelas.kategori)
            intent.putExtra("deskripsi", kelas.deskripsi)
            intent.putExtra("harga", kelas.harga)
            intent.putExtra("modul", kelas.modul)
        }
        startActivity(intent)
    }

    // GET kelas milik kreator ini
    private fun loadKelas() {
        lifecycleScope.launch {
            try {
                val kelas = RetrofitClient.service.getKelasKreator(
                    RetrofitClient.API_KEY, "eq.$email"
                )
                adapter.updateKelas(kelas)
                binding.tvEmpty.isVisible = kelas.isEmpty()
                binding.tvJumlahKelas.text = kelas.size.toString()
            } catch (e: Exception) {
                Toast.makeText(this@DashboardKreatorActivity, "Gagal memuat daftar kelas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // DELETE kelas dengan konfirmasi
    private fun confirmDelete(kelas: KelasKreator) {
        AlertDialog.Builder(this)
            .setTitle("Hapus kelas")
            .setMessage("Hapus kelas '${kelas.judul}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteKelasKreator(
                            RetrofitClient.API_KEY, "eq.${kelas.id}"
                        )
                        if (response.isSuccessful) loadKelas()
                        else Toast.makeText(
                            this@DashboardKreatorActivity,
                            "Gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@DashboardKreatorActivity,
                            "Koneksi gagal", Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }.show()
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
