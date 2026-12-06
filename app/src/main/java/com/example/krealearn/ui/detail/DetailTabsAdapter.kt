package com.example.krealearn.ui.detail

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class DetailTabsAdapter(activity: FragmentActivity) :
    FragmentStateAdapter(activity) {
    // Jumlah total tab yang ada
    override fun getItemCount(): Int = 3

    // Menentukan Fragment yang ditampilkan berdasarkan posisi tab
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TabTentangFragment()
            1 -> TabKurikulumFragment()
            2 -> TabUlasanFragment()
            else -> throw IllegalStateException("Posisi tidak valid")
        }
    }
}