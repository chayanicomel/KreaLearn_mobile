package com.example.krealearn.ui.kelassaya

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.krealearn.R
import com.example.krealearn.data.DataKelasSaya
import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.databinding.FragmentKelasSayaBinding
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class KelasSayaFragment : Fragment() {

    private var _binding: FragmentKelasSayaBinding? = null
    private val binding get() = _binding!!
    private val targetMingguan = 5
    private var email = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentKelasSayaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val nama = sharedPref.getString("username", "Kreator") ?: "Kreator"
        email = sharedPref.getString("email", "") ?: ""
        binding.tvAvatar.text = nama.take(1).uppercase()

        // 1. Pasang adapter ke ViewPager2
        binding.vpKelasSaya.adapter = KelasSayaTabsAdapter(this)
        // 2. Hubungkan TabLayout dan ViewPager2
        TabLayoutMediator(binding.tabKelasSaya, binding.vpKelasSaya) { tab, position ->
            when (position) {
                0 -> tab.text = "Sedang Belajar"
                1 -> tab.text = "Selesai"
            }
        }.attach()

        binding.btnNotifikasi.setOnClickListener {
            Toast.makeText(requireContext(), "Belum ada notifikasi baru", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        muatRingkasan()
    }

    // Hitung badge tab dan target mingguan dari data Supabase
    private fun muatRingkasan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.service.getProgres(RetrofitClient.API_KEY, "eq.$email")
                if (_binding == null) return@launch
                val jumlahSelesai = hasil.filter { DataKelasSaya.sudahSelesai(it) }.size
                val jumlahSedang = hasil.size - jumlahSelesai

                // Badge angka pada tab
                pasangBadge(0, jumlahSedang)
                pasangBadge(1, jumlahSelesai)

                // Target: jumlah modul yang selesai dari kelas yang sedang dipelajari
                var modulSelesai = 0
                for (p in hasil) {
                    if (!DataKelasSaya.sudahSelesai(p)) modulSelesai += p.modulSelesai
                }
                if (modulSelesai > targetMingguan) modulSelesai = targetMingguan
                val sisa = targetMingguan - modulSelesai

                binding.tvTarget.text = "Target Pekan Ini: $modulSelesai/$targetMingguan Modul 🎉"
                binding.tvTargetPersen.text = "${modulSelesai * 100 / targetMingguan}%"
                binding.progressTarget.progress = modulSelesai
                binding.tvTargetPesan.text = if (sisa == 0) {
                    "Luar biasa! Target pekan ini tercapai."
                } else {
                    "Hebat! $sisa modul lagi untuk raih target pekan ini."
                }
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun pasangBadge(posisi: Int, jumlah: Int) {
        val tab = binding.tabKelasSaya.getTabAt(posisi) ?: return
        val badge = tab.getOrCreateBadge()
        badge.isVisible = jumlah > 0
        badge.number = jumlah
        badge.backgroundColor = ContextCompat.getColor(requireContext(), R.color.yellow_primary)
        badge.badgeTextColor = ContextCompat.getColor(requireContext(), R.color.text_primary)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
