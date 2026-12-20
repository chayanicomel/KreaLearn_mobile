package com.example.krealearn.data

import com.example.krealearn.R
import com.example.krealearn.data.model.Kreator

object DataKreator {

    val semua: List<Kreator> = listOf(
        Kreator("Mbak Siti Nurhaliza", "Kriya Artisan", "Yogyakarta", R.drawable.avatar_siti,
            "10+ tahun berkarya kerajinan serat alami."),
        Kreator("Mas Budi", "Ilustrator", "Bandung", R.drawable.avatar_budi,
            "Ilustrator digital & pengajar lettering."),
        Kreator("Chef Adrian", "Food Stylist", "Jakarta", R.drawable.avatar_adrian,
            "Food stylist untuk brand kuliner lokal."),
        Kreator("Nadia Kirana", "Illustrator & Doodler", "Bali", R.drawable.avatar_nadia,
            "Perancang maskot untuk lebih dari 50 UMKM."),
        Kreator("Bimo Crafty", "Keramik & Kriya", "Solo", R.drawable.avatar_bimo,
            "Pemilik studio keramik rumahan."),
        Kreator("Aris Prasetyo", "Visual Designer & Illustrator", "Pekanbaru", R.drawable.avatar_arlo,
            "Desainer poster acara musik dan festival."),
        Kreator("Dimas Film", "Videografer", "Bali", R.drawable.avatar_dimas,
            "Pembuat film pendek dan konten Reels."),
        Kreator("Chef Rian", "Baker", "Bali", R.drawable.avatar_rian,
            "Baker sourdough rumahan sejak 2018."),
        Kreator("Rani Putri", "Produser Musik", "Medan", R.drawable.avatar_rani,
            "Produser musik lo-fi dan jingle iklan."),
        Kreator("Dewi Nurhaliza", "Hand Lettering Artist", "Malang", R.drawable.avatar_dewi,
            "Penulis tangan untuk kartu dan hampers.")
    )

    fun cariByNama(nama: String): Kreator? {
        return semua.find { it.nama == nama }
    }
}
