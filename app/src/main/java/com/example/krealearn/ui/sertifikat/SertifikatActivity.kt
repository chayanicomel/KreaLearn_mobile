package com.example.krealearn.ui.sertifikat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.krealearn.R
import com.example.krealearn.data.DataKelas
import com.example.krealearn.data.model.Kelas
import com.example.krealearn.databinding.ActivitySertifikatBinding
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SertifikatActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySertifikatBinding
    private lateinit var kelas: Kelas
    private var nama = ""
    private var nomorSertifikat = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySertifikatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Sertifikat Kelulusan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val hasil = DataKelas.cariById(intent.getIntExtra("KELAS_ID", 0))
        if (hasil == null) {
            finish()
            return
        }
        kelas = hasil
        nama = getSharedPreferences("user_pref", MODE_PRIVATE).getString("username", "Kreator") ?: "Kreator"

        // Isi sertifikat
        val tanggal = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
        val tahun = SimpleDateFormat("yyyy", Locale.forLanguageTag("id-ID")).format(Date())
        nomorSertifikat = "KL-$tahun-CRT-${kelas.id.toString().padStart(4, '0')}"
        binding.tvNamaPeserta.text = nama
        binding.tvKelasSertifikat.text = "\"${kelas.judul}\""
        binding.tvKreatorSertifikat.text = kelas.kreator
        binding.tvTanggal.text = "Tanggal: $tanggal"
        binding.tvNomorSertifikat.text = "No: $nomorSertifikat"

        binding.btnUnduh.setOnClickListener { unduhPdf() }
        binding.btnBagikan.setOnClickListener { bagikan() }
        binding.btnWhatsapp.setOnClickListener { bagikan() }
        binding.btnStories.setOnClickListener { bagikan() }
        binding.btnLinkedin.setOnClickListener { bagikan() }
        binding.btnSalin.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Sertifikat", teksBagikan()))
            Toast.makeText(this, "Teks sertifikat disalin", Toast.LENGTH_SHORT).show()
        }
    }

    private fun teksBagikan(): String {
        return "Aku baru saja lulus kelas \"${kelas.judul}\" bersama ${kelas.kreator} di KreaLearn! 🎓 No. sertifikat: $nomorSertifikat"
    }

    private fun bagikan() {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, teksBagikan())
        startActivity(Intent.createChooser(intent, "Bagikan pencapaian"))
    }

    // [di luar modul] Mengubah kartu sertifikat menjadi file PDF
    private fun unduhPdf() {
        val kartu = binding.cardSertifikat
        val pdf = PdfDocument()
        val halaman = pdf.startPage(PdfDocument.PageInfo.Builder(kartu.width, kartu.height, 1).create())
        kartu.draw(halaman.canvas)
        pdf.finishPage(halaman)

        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Sertifikat_$nomorSertifikat.pdf")
        try {
            val output = FileOutputStream(file)
            pdf.writeTo(output)
            output.close()
            Toast.makeText(this, "Sertifikat tersimpan:\n${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal menyimpan PDF", Toast.LENGTH_SHORT).show()
        }
        pdf.close()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_sertifikat, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_bagikan -> {
                bagikan()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
