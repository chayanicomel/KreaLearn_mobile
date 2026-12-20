package com.example.krealearn.ui.splash

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.krealearn.databinding.ActivitySplashScreenBinding
import com.example.krealearn.ui.auth.LoginActivity
import com.example.krealearn.ui.main.BaseActivity
import com.example.krealearn.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val isLogin = sharedPref.getBoolean("isLogin", false)
        val onboardingSelesai = sharedPref.getBoolean("onboarding_selesai", false)

        lifecycleScope.launch {
            // Bilah progres naik 0% -> 100% selama 2 detik
            for (i in 1..20) {
                delay(100)
                binding.progressSplash.progress = i * 5
                binding.tvPersen.text = "${i * 5}%"
            }

            // Tentukan halaman tujuan
            val tujuan = if (isLogin) {
                BaseActivity::class.java
            } else if (!onboardingSelesai) {
                OnboardingActivity::class.java
            } else {
                LoginActivity::class.java
            }
            startActivity(Intent(this@SplashScreenActivity, tujuan))
            finish()
        }
    }
}
