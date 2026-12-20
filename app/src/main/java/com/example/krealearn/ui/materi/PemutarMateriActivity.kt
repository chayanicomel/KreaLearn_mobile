package com.example.krealearn.ui.materi

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.DataKreator
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.ActivityPemutarMateriBinding
import com.example.krealearn.ui.kuis.KuisActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PemutarMateriActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPemutarMateriBinding
    private lateinit var kelas: Kelas
    private lateinit var adapter: ModulAdapter
    private var email = ""
    private var progresId = 0L       // id baris progres di Supabase
    private var modulSelesai = 0
    private var modulAktif = 0
    private var sedangPutar = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPemutarMateriBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Pemutar Materi"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        email = getSharedPreferences("user_pref", MODE_PRIVATE).getString("email", "") ?: ""
        val hasil = DataKelas.cariById(intent.getIntExtra("KELAS_ID", 0))
        if (hasil == null) {
            finish()
            return
        }
        kelas = hasil

        val kreator = DataKreator.cariByNama(kelas.kreator)
        binding.tvKreator.text = "${kelas.kreator} • ${kelas.kategori} ${kreator?.kota ?: ""}"
        binding.tvDeskripsiModul.text = kelas.tentang
        binding.tvJudulKuis.text = "Modul ${kelas.kurikulum.size + 1}: Evaluasi & Kuis Akhir"
        binding.tvTotalMenit.text = "Total ${kelas.durasiModul.sum()} menit"
        Glide.with(this).load(kelas.gambar).into(binding.imgVideo)

        adapter = ModulAdapter(kelas.kurikulum, kelas.durasiModul) { posisi -> pilihModul(posisi) }
        binding.rvModul.layoutManager = LinearLayoutManager(this)
        binding.rvModul.adapter = adapter

        binding.btnPlay.setOnClickListener { putarAtauJeda() }
        binding.btnTandaiSelesai.setOnClickListener { tandaiSelesai() }
        binding.btnSebelumnya.setOnClickListener {
            if (modulAktif > 0) pilihModul(modulAktif - 1)
        }
        binding.itemKuis.setOnClickListener { bukaKuis() }

        binding.btnRangkuman.setOnClickListener {
            Toast.makeText(this, "Rangkuman PDF sedang disiapkan", Toast.LENGTH_SHORT).show()
        }
        binding.btnTanyaMentor.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tanya Mentor")
                .setMessage("Pertanyaanmu akan dijawab ${kelas.kreator} di grup diskusi kelas maksimal 1x24 jam.")
                .setPositiveButton("OK", null)
                .show()
        }
        binding.btnCatatan.setOnClickListener {
            Toast.makeText(this, "Modul disimpan ke catatan", Toast.LENGTH_SHORT).show()
        }

        muatProgres()
    }

    // GET progres kelas ini. Kalau belum ada, otomatis didaftarkan (POST)
    private fun muatProgres() {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.service
                var daftar = api.getProgres(RetrofitClient.API_KEY, "eq.$email")
                var progres = daftar.find { it.kelasId == kelas.id }
                if (progres == null) {
                    val body = mapOf(
                        "email" to email,
                        "kelas_id" to kelas.id.toString(),
                        "modul_selesai" to "0"
                    )
                    api.addProgres(RetrofitClient.API_KEY, body)
                    daftar = api.getProgres(RetrofitClient.API_KEY, "eq.$email")
                    progres = daftar.find { it.kelasId == kelas.id }
                }
                if (progres != null) {
                    progresId = progres.id
                    modulSelesai = progres.modulSelesai
                }
            } catch (e: Exception) {
                Toast.makeText(this@PemutarMateriActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            }
            // Modul aktif = modul berikutnya yang belum selesai
            modulAktif = if (modulSelesai < kelas.kurikulum.size) modulSelesai else kelas.kurikulum.size - 1
            tampilkan()
        }
    }

    private fun tampilkan() {
        val total = kelas.kurikulum.size
        binding.tvModulAktif.text = kelas.kurikulum[modulAktif]
        // Total modul + 1 kuis akhir (sesuai design: "Modul 3 dari 8")
        val totalDenganKuis = total + 1
        val persenModul = modulSelesai * 100 / totalDenganKuis
        binding.tvJumlahSelesai.text = "${modulAktif + 1} dari $totalDenganKuis"
        binding.tvProgresModul.text = "Modul ${modulAktif + 1} dari $totalDenganKuis"
        binding.tvProgresPersen.text = "$persenModul% Selesai"
        binding.progressModul.progress = persenModul
        binding.tvWaktuVideo.text = "00:00 / ${kelas.durasiModul[modulAktif]}:00"
        binding.progressVideo.progress = 0
        sedangPutar = false
        binding.btnPlay.setImageResource(R.drawable.ic_play)

        if (modulSelesai >= total) {
            binding.btnTandaiSelesai.text = "Ikuti Kuis Evaluasi"
        } else if (modulAktif == total - 1) {
            binding.btnTandaiSelesai.text = "Tandai Selesai & Ikuti Kuis"
        } else {
            binding.btnTandaiSelesai.text = "Tandai Selesai & Lanjut"
        }

        adapter.modulSelesai = modulSelesai
        adapter.modulAktif = modulAktif
        adapter.notifyDataSetChanged()
    }

    private fun pilihModul(posisi: Int) {
        if (posisi <= modulSelesai) {
            modulAktif = posisi
            tampilkan()
        } else {
            Toast.makeText(this, "Selesaikan modul sebelumnya dulu ya 🔒", Toast.LENGTH_SHORT).show()
        }
    }

    // Simulasi video berjalan (progres naik setiap 0,15 detik)
    private fun putarAtauJeda() {
        sedangPutar = !sedangPutar
        if (sedangPutar) {
            binding.btnPlay.setImageResource(R.drawable.ic_pause)
            lifecycleScope.launch {
                val totalDetik = kelas.durasiModul[modulAktif] * 60
                while (sedangPutar && binding.progressVideo.progress < 100) {
                    delay(150)
                    binding.progressVideo.progress = binding.progressVideo.progress + 1
                    val detik = totalDetik * binding.progressVideo.progress / 100
                    binding.tvWaktuVideo.text =
                        "%02d:%02d / %d:00".format(detik / 60, detik % 60, kelas.durasiModul[modulAktif])
                }
                if (binding.progressVideo.progress >= 100) {
                    sedangPutar = false
                    binding.btnPlay.setImageResource(R.drawable.ic_play)
                }
            }
        } else {
            binding.btnPlay.setImageResource(R.drawable.ic_play)
        }
    }

    // PATCH jumlah modul selesai ke Supabase
    private fun tandaiSelesai() {
        val total = kelas.kurikulum.size
        if (modulSelesai >= total) {
            bukaKuis()
            return
        }
        if (modulAktif < modulSelesai) {
            // Modul ini sudah selesai sebelumnya, langsung ke modul berikutnya
            modulAktif = modulSelesai
            tampilkan()
            return
        }
        binding.btnTandaiSelesai.isEnabled = false
        lifecycleScope.launch {
            try {
                val baru = modulSelesai + 1
                val response = RetrofitClient.service.editProgres(
                    RetrofitClient.API_KEY,
                    "eq.$progresId",
                    mapOf("modul_selesai" to baru.toString())
                )
                if (response.isSuccessful) {
                    modulSelesai = baru
                    if (modulSelesai >= total) {
                        tampilkan()
                        bukaKuis()
                    } else {
                        modulAktif = modulSelesai
                        tampilkan()
                        Toast.makeText(this@PemutarMateriActivity, "Modul selesai! 🎉", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@PemutarMateriActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@PemutarMateriActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            }
            binding.btnTandaiSelesai.isEnabled = true
        }
    }

    private fun bukaKuis() {
        if (modulSelesai < kelas.kurikulum.size) {
            Toast.makeText(this, "Selesaikan semua modul untuk membuka kuis 🔒", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, KuisActivity::class.java)
        intent.putExtra("KELAS_ID", kelas.id)
        startActivity(intent)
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
