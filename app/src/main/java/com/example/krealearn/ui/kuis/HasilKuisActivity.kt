package com.example.krealearn.ui.kuis

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.krealearn.R
import com.example.krealearn.data.DataKuis
import com.example.krealearn.databinding.ActivityHasilKuisBinding
import com.example.krealearn.ui.main.BaseActivity
import com.example.krealearn.ui.sertifikat.SertifikatActivity

class HasilKuisActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHasilKuisBinding
    private val nilaiLulus = 70

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHasilKuisBinding.inflate(layoutInflater)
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

        // Data dari KuisActivity
        val kelasId = intent.getIntExtra("KELAS_ID", 0)
        val skor = intent.getIntExtra("SKOR", 0)
        val benar = intent.getIntExtra("BENAR", 0)
        val salah = intent.getIntExtra("SALAH", 0)
        val durasi = intent.getIntExtra("DURASI", 0)
        val jawaban = intent.getIntArrayExtra("JAWABAN") ?: IntArray(0)
        val nama = getSharedPreferences("user_pref", MODE_PRIVATE).getString("username", "Kreator")
        val lulus = skor >= nilaiLulus

        binding.tvSkor.text = "$skor /100"
        binding.progressSkor.progress = skor
        binding.tvBenar.text = "$benar Soal"
        binding.tvSalah.text = "$salah Soal"
        binding.tvDurasi.text = "%02d:%02d".format(durasi / 60, durasi % 60)
        binding.tvAkurasi.text = "$skor%"

        // Bintang: setiap 20 poin = 1 bintang
        val jumlahBintang = skor / 20
        binding.tvBintang.text = "★".repeat(jumlahBintang) + "☆".repeat(5 - jumlahBintang)

        if (lulus) {
            binding.tvJudulHasil.text = "Luar Biasa, $nama! 🎉"
            binding.tvPesanHasil.text =
                "Kamu berhasil menyelesaikan evaluasi kelas ini dengan gemilang dan penuh kreativitas."
            binding.tvStatusLulus.text = "LULUS DENGAN BAIK"
            binding.tvSelisih.text = "+${skor - nilaiLulus} Poin di atas target"
            binding.tvCatatan.text =
                "Pemahaman materimu sudah matang. Pertahankan dan bagikan karyamu ke komunitas!"
            binding.btnLihatSertifikat.visibility = View.VISIBLE
        } else {
            binding.tvJudulHasil.text = "Hampir Berhasil, $nama!"
            binding.tvPesanHasil.text =
                "Skor minimal untuk lulus adalah $nilaiLulus. Ulas kembali materinya lalu coba lagi ya."
            binding.tvStatusLulus.text = "BELUM LULUS"
            binding.tvSelisih.text = "Kurang ${nilaiLulus - skor} poin"
            binding.tvCatatan.text =
                "Tonton ulang modul yang terasa sulit, lalu ulangi kuis. Kamu pasti bisa!"
            binding.btnLihatSertifikat.visibility = View.GONE
            binding.btnUlasJawaban.text = "Ulangi Kuis"
        }

        binding.btnLihatSertifikat.setOnClickListener {
            val i = Intent(this, SertifikatActivity::class.java)
            i.putExtra("KELAS_ID", kelasId)
            startActivity(i)
        }

        binding.btnUlasJawaban.setOnClickListener {
            if (lulus) {
                tampilkanPembahasan(jawaban)
            } else {
                val i = Intent(this, KuisActivity::class.java)
                i.putExtra("KELAS_ID", kelasId)
                startActivity(i)
                finish()
            }
        }

        binding.btnDashboard.setOnClickListener {
            val i = Intent(this, BaseActivity::class.java)
            i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(i)
            finish()
        }
    }

    // Menampilkan jawaban benar setiap soal
    private fun tampilkanPembahasan(jawaban: IntArray) {
        var teks = ""
        for (i in DataKuis.soal.indices) {
            val soal = DataKuis.soal[i]
            val tanda = if (jawaban.getOrNull(i) == soal.jawaban) "✅" else "❌"
            teks += "${i + 1}. ${soal.pertanyaan}\n$tanda Jawaban benar: ${soal.pilihan[soal.jawaban]}\n\n"
        }
        AlertDialog.Builder(this)
            .setTitle("Pembahasan Jawaban")
            .setMessage(teks)
            .setPositiveButton("Tutup", null)
            .show()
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
