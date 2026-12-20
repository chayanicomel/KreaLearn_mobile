package com.example.krealearn.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.krealearn.databinding.ActivityOnboardingBinding
import com.example.krealearn.ui.auth.LoginActivity

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val fragmentsList = listOf(
            Onboarding1Fragment(),
            Onboarding2Fragment(),
            Onboarding3Fragment()
        )
        binding.onboardingViewPager.adapter = OnboardingAdapter(this, fragmentsList)
        binding.dotIndicator.attachTo(binding.onboardingViewPager)

        // Teks tombol berubah sesuai halaman yang sedang tampil
        binding.onboardingViewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    if (position == fragmentsList.size - 1) {
                        binding.btnLanjutkan.text = "Mulai Berkarya Sekarang"
                    } else {
                        binding.btnLanjutkan.text = "Lanjutkan (${position + 1}/${fragmentsList.size})"
                    }
                }
            }
        )

        binding.btnLanjutkan.setOnClickListener {
            val posisi = binding.onboardingViewPager.currentItem
            if (posisi < fragmentsList.size - 1) {
                binding.onboardingViewPager.currentItem = posisi + 1
            } else {
                selesaiOnboarding()
            }
        }

        binding.btnLewati.setOnClickListener { selesaiOnboarding() }
        binding.tvSudahPunyaAkun.setOnClickListener { selesaiOnboarding() }
    }

    private fun selesaiOnboarding() {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        sharedPref.edit().putBoolean("onboarding_selesai", true).apply()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
