package com.example.krealearn.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.krealearn.R
import com.example.krealearn.data.DataKelasSaya
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.databinding.ActivityLoginBinding
import com.example.krealearn.ui.main.BaseActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var modeDaftar = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Pindah tab Masuk / Daftar
        binding.toggleMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                modeDaftar = checkedId == R.id.btnTabDaftar
                aturTampilan()
            }
        }

        binding.tvGantiMode.setOnClickListener {
            if (modeDaftar) {
                binding.toggleMode.check(R.id.btnTabMasuk)
            } else {
                binding.toggleMode.check(R.id.btnTabDaftar)
            }
        }

        binding.btnLogin.setOnClickListener { prosesForm() }

        binding.tvLupaSandi.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Lupa Kata Sandi")
                .setMessage("Hubungi tim KreaLearn di bantuan@krealearn.id untuk mengatur ulang kata sandi.")
                .setPositiveButton("OK", null)
                .show()
        }

        binding.btnGoogle.setOnClickListener {
            Toast.makeText(this, "Masuk dengan Google segera hadir", Toast.LENGTH_SHORT).show()
        }
    }

    private fun aturTampilan() {
        if (modeDaftar) {
            binding.layoutNama.visibility = View.VISIBLE
            binding.tvLupaSandi.visibility = View.GONE
            binding.btnLogin.text = "Daftar Sekarang"
            binding.tvLoginSubtitle.text = "Buat akun baru dan mulai perjalanan kreatifmu."
            binding.tvGantiMode.text = "Sudah punya akun? Masuk"
        } else {
            binding.layoutNama.visibility = View.GONE
            binding.tvLupaSandi.visibility = View.VISIBLE
            binding.btnLogin.text = "Masuk"
            binding.tvLoginSubtitle.text = "Masuk ke akun KreaLearn dan lanjutkan eksplorasi kreatifmu."
            binding.tvGantiMode.text = "Belum punya akun? Daftar"
        }
    }

    private fun prosesForm() {
        val nama = binding.etNama.text.toString().trim()
        val email = binding.etEmail.text.toString().trim().lowercase()
        val password = binding.etPassword.text.toString()

        if (!email.contains("@") || password.length < 6) {
            tampilGagal("Email harus valid dan kata sandi minimal 6 karakter.")
            return
        }
        if (modeDaftar && nama.isBlank()) {
            tampilGagal("Nama lengkap wajib diisi.")
            return
        }

        binding.btnLogin.isEnabled = false
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.service
                // GET pengguna berdasarkan email
                val hasil = api.getPengguna(RetrofitClient.API_KEY, "eq.$email")

                if (modeDaftar) {
                    if (hasil.isNotEmpty()) {
                        tampilGagal("Email sudah terdaftar, silakan masuk.")
                    } else {
                        // POST pengguna baru
                        val data = mapOf("nama" to nama, "email" to email, "password" to password)
                        val response = api.addPengguna(RetrofitClient.API_KEY, data)
                        if (response.isSuccessful) {
                            DataKelasSaya.isiDataAwal(email)
                            simpanSesi(nama, email)
                        } else {
                            tampilGagal("Gagal mendaftar: ${response.code()}")
                        }
                    }
                } else {
                    if (hasil.isEmpty() || hasil[0].password != password) {
                        tampilGagal("Email atau kata sandi salah.")
                    } else {
                        DataKelasSaya.isiDataAwal(email)
                        simpanSesi(hasil[0].nama, email)
                    }
                }
            } catch (e: Exception) {
                // SEMENTARA: Supabase belum dibuat, tetap masuk tanpa database
                // (kembalikan ke Toast "Koneksi gagal" setelah Supabase siap)
                Toast.makeText(this@LoginActivity, "Mode offline (Supabase belum tersambung)", Toast.LENGTH_SHORT).show()
                val namaSementara = if (nama.isBlank()) email.substringBefore("@") else nama
                simpanSesi(namaSementara, email)
            }
            binding.btnLogin.isEnabled = true
        }
    }

    private fun simpanSesi(nama: String, email: String) {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putBoolean("isLogin", true)
        editor.putString("username", nama)
        editor.putString("email", email)
        editor.apply()

        startActivity(Intent(this, BaseActivity::class.java))
        finish()
    }

    private fun tampilGagal(pesan: String) {
        AlertDialog.Builder(this)
            .setTitle(if (modeDaftar) "Daftar Gagal" else "Login Gagal")
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
