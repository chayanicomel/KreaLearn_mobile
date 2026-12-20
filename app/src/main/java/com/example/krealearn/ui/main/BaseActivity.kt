package com.example.krealearn.ui.main

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.krealearn.R
import com.example.krealearn.databinding.ActivityBaseBinding
import com.example.krealearn.ui.home.HomeFragment
import com.example.krealearn.ui.jelajah.JelajahFragment
import com.example.krealearn.ui.kelassaya.KelasSayaFragment
import com.example.krealearn.ui.profil.AkunFragment

class BaseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // bawah dibiarkan 0, BottomNavigationView mengatur jaraknya sendiri
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Menampilkan fragment pertama (Beranda) secara default
        replaceFragment(HomeFragment())

        // Titik kuning kecil di ikon Kelas Saya (sesuai design)
        val badge = binding.bottomNavView.getOrCreateBadge(R.id.kelas_saya)
        badge.backgroundColor = ContextCompat.getColor(this, R.color.yellow_primary)
        badge.isVisible = true

        binding.bottomNavView.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.jelajah -> {
                    replaceFragment(JelajahFragment())
                    true
                }
                R.id.kelas_saya -> {
                    replaceFragment(KelasSayaFragment())
                    true
                }
                R.id.akun -> {
                    replaceFragment(AkunFragment())
                    true
                }
                else -> false // false jika item tidak dikenal
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}
