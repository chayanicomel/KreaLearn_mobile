package com.example.krealearn.ui.kelassaya

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

// Adapter tab di dalam Fragment (Kelas Saya)
class KelasSayaTabsAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    // Jumlah total tab yang ada
    override fun getItemCount(): Int = 2

    // Menentukan Fragment yang ditampilkan berdasarkan posisi tab
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TabSedangBelajarFragment()
            1 -> TabSelesaiFragment()
            else -> throw IllegalStateException("Posisi tidak valid")
        }
    }
}
