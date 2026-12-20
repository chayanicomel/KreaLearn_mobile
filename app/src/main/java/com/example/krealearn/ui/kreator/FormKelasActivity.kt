package com.example.krealearn.ui.kreator

import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.databinding.ActivityFormKelasBinding
import com.example.krealearn.databinding.ItemModulFormBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

// Satu form untuk tambah (POST) dan edit (PATCH) kelas
class FormKelasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormKelasBinding
    private val daftarModul = mutableListOf<String>()

    // [di luar modul] Memilih gambar dari galeri untuk pratinjau sampul
    private val pilihGambar = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            binding.cardPratinjau.visibility = View.VISIBLE
            Glide.with(this).load(uri).into(binding.imgPratinjau)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFormKelasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val isEdit = intent.hasExtra("id")
        val kelasId = intent.getLongExtra("id", 0)
        val email = getSharedPreferences("user_pref", MODE_PRIVATE).getString("email", "") ?: ""

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = if (isEdit) "Edit Kelas" else "Buat Kelas Baru"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        // Mode edit: tampilkan data lama
        if (isEdit) {
            binding.etJudul.setText(intent.getStringExtra("judul"))
            binding.etDeskripsi.setText(intent.getStringExtra("deskripsi"))
            binding.etHarga.setText(intent.getStringExtra("harga"))
            val kategori = intent.getStringExtra("kategori")
            for (i in 0 until binding.chipGroupKategori.childCount) {
                val chip = binding.chipGroupKategori.getChildAt(i) as Chip
                if (chip.text.toString() == kategori) chip.isChecked = true
            }
            val modul = intent.getStringExtra("modul") ?: ""
            daftarModul.addAll(modul.split("\n").filter { it.isNotBlank() })
            binding.btnTerbitkan.text = "Update Kelas"
        }
        tampilkanModul()

        binding.btnPilihFoto.setOnClickListener { pilihGambar.launch("image/*") }
        binding.btnTambahModul.setOnClickListener { tambahModul() }

        binding.btnSimpanDraf.setOnClickListener { simpan(isEdit, kelasId, email, "Draf") }
        binding.btnTerbitkan.setOnClickListener { simpan(isEdit, kelasId, email, "Aktif") }
    }

    // Menampilkan daftar modul sebagai kartu (tekan lama kartu untuk menghapus)
    private fun tampilkanModul() {
        binding.tvJumlahModul.text = "${daftarModul.size} Modul"
        binding.layoutDaftarModul.removeAllViews()
        binding.tvModulKosong.visibility = if (daftarModul.isEmpty()) View.VISIBLE else View.GONE
        for (i in daftarModul.indices) {
            val baris = ItemModulFormBinding.inflate(layoutInflater, binding.layoutDaftarModul, false)
            baris.tvNomorModulForm.text = if (i < 9) "Modul 0${i + 1}" else "Modul ${i + 1}"
            baris.tvJudulModulForm.text = daftarModul[i]
            baris.root.setOnLongClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Hapus modul")
                    .setMessage("Hapus '${daftarModul[i]}'?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus") { _, _ ->
                        daftarModul.removeAt(i)
                        tampilkanModul()
                    }
                    .show()
                true
            }
            binding.layoutDaftarModul.addView(baris.root)
        }
    }

    private fun tambahModul() {
        val input = EditText(this)
        input.hint = "Contoh: Pengenalan Alat & Bahan"
        AlertDialog.Builder(this)
            .setTitle("Tambah Modul ${daftarModul.size + 1}")
            .setView(input)
            .setPositiveButton("Tambah") { _, _ ->
                val judul = input.text.toString().trim()
                if (judul.isNotBlank()) {
                    daftarModul.add(judul)
                    tampilkanModul()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun simpan(isEdit: Boolean, kelasId: Long, email: String, status: String) {
        val judul = binding.etJudul.text.toString().trim()
        val deskripsi = binding.etDeskripsi.text.toString().trim()
        val harga = binding.etHarga.text.toString().trim()
        val chipId = binding.chipGroupKategori.checkedChipId

        if (judul.isBlank() || deskripsi.isBlank() || harga.isBlank() || chipId == View.NO_ID) {
            Toast.makeText(this, "Isi judul, kategori, deskripsi, dan harga", Toast.LENGTH_SHORT).show()
            return
        }
        if (status == "Aktif" && daftarModul.isEmpty()) {
            Toast.makeText(this, "Tambahkan minimal 1 modul sebelum terbit", Toast.LENGTH_SHORT).show()
            return
        }
        val kategori = binding.chipGroupKategori.findViewById<Chip>(chipId).text.toString()

        val data = mapOf(
            "email_kreator" to email,
            "judul" to judul,
            "kategori" to kategori,
            "deskripsi" to deskripsi,
            "harga" to harga,
            "modul" to daftarModul.joinToString("\n"),
            "status" to status
        )

        binding.btnSimpanDraf.isEnabled = false
        binding.btnTerbitkan.isEnabled = false
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.service
                val response = if (isEdit) {
                    api.editKelasKreator(RetrofitClient.API_KEY, "eq.$kelasId", data)
                } else {
                    api.addKelasKreator(RetrofitClient.API_KEY, data)
                }
                if (response.isSuccessful) {
                    Toast.makeText(
                        this@FormKelasActivity,
                        if (status == "Aktif") "Kelas diterbitkan 🎉" else "Draf tersimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@FormKelasActivity,
                        "Gagal: ${response.code()}", Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@FormKelasActivity,
                    "Koneksi gagal", Toast.LENGTH_SHORT
                ).show()
            }
            binding.btnSimpanDraf.isEnabled = true
            binding.btnTerbitkan.isEnabled = true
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
