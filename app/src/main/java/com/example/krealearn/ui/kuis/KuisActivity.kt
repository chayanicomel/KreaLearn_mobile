package com.example.krealearn.ui.kuis

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.DataKuis
import com.example.krealearn.databinding.ActivityKuisBinding

class KuisActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKuisBinding
    private var kelasId = 0
    private var nomor = 0                                   // index soal yang tampil
    private val jawabanUser = IntArray(DataKuis.soal.size) { -1 } // -1 = belum dijawab
    private var waktuMulai = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKuisBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Kuis"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        kelasId = intent.getIntExtra("KELAS_ID", 0)
        val kelas = DataKelas.cariById(kelasId)
        if (kelas != null) {
            binding.tvNamaKelas.text = kelas.judul
            Glide.with(this).load(kelas.gambar).into(binding.imgReferensi)
        }
        binding.progressKuis.max = DataKuis.soal.size
        waktuMulai = System.currentTimeMillis()
        tampilSoal()

        binding.btnSebelumnya.setOnClickListener {
            simpanJawaban()
            if (nomor > 0) {
                nomor--
                tampilSoal()
            }
        }

        binding.btnSelanjutnya.setOnClickListener {
            simpanJawaban()
            if (jawabanUser[nomor] == -1) {
                Toast.makeText(this, "Pilih jawaban dulu ya", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (nomor < DataKuis.soal.size - 1) {
                nomor++
                tampilSoal()
            } else {
                selesaiKuis()
            }
        }
    }

    private fun tampilSoal() {
        val soal = DataKuis.soal[nomor]
        binding.tvNomorSoal.text = "Soal ${nomor + 1} dari ${DataKuis.soal.size}"
        binding.tvKodeSoal.text = "Q${nomor + 1}"
        binding.progressKuis.progress = nomor + 1
        binding.tvPertanyaan.text = soal.pertanyaan
        binding.rbPilihan1.text = "Pilihan A\n${soal.pilihan[0]}"
        binding.rbPilihan2.text = "Pilihan B\n${soal.pilihan[1]}"
        binding.rbPilihan3.text = "Pilihan C\n${soal.pilihan[2]}"
        binding.rbPilihan4.text = "Pilihan D\n${soal.pilihan[3]}"

        // Tampilkan lagi jawaban yang sudah dipilih sebelumnya
        binding.rgPilihan.clearCheck()
        when (jawabanUser[nomor]) {
            0 -> binding.rbPilihan1.isChecked = true
            1 -> binding.rbPilihan2.isChecked = true
            2 -> binding.rbPilihan3.isChecked = true
            3 -> binding.rbPilihan4.isChecked = true
        }

        binding.btnSebelumnya.isEnabled = nomor > 0
        binding.btnSelanjutnya.text =
            if (nomor == DataKuis.soal.size - 1) "Selesai" else "Selanjutnya"
    }

    private fun simpanJawaban() {
        jawabanUser[nomor] = when (binding.rgPilihan.checkedRadioButtonId) {
            R.id.rbPilihan1 -> 0
            R.id.rbPilihan2 -> 1
            R.id.rbPilihan3 -> 2
            R.id.rbPilihan4 -> 3
            else -> -1
        }
    }

    private fun selesaiKuis() {
        var benar = 0
        for (i in DataKuis.soal.indices) {
            if (jawabanUser[i] == DataKuis.soal[i].jawaban) benar++
        }
        val total = DataKuis.soal.size
        val durasiDetik = ((System.currentTimeMillis() - waktuMulai) / 1000).toInt()

        val intent = Intent(this, HasilKuisActivity::class.java)
        intent.putExtra("KELAS_ID", kelasId)
        intent.putExtra("SKOR", benar * 100 / total)
        intent.putExtra("BENAR", benar)
        intent.putExtra("SALAH", total - benar)
        intent.putExtra("DURASI", durasiDetik)
        intent.putExtra("JAWABAN", jawabanUser)
        startActivity(intent)
        finish()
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
