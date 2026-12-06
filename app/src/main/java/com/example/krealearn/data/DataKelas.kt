package com.example.krealearn.data

import com.example.krealearn.data.model.Kelas

object DataKelas {

    val semua: List<Kelas> = listOf(
        Kelas(
            id = 1,
            judul = "Merajut Tas Macrame Bohemian",
            kreator = "Mbak Siti",
            kategori = "Kriya",
            harga = "Rp 89.000",
            rating = 4.9,
            jumlahUlasan = 1200,
            durasi = "2j 15m",
            gambarUrl = "https://picsum.photos/seed/macrame/600/400",
            tentang = "Belajar merajut tas macrame bohemian dari dasar sampai jadi, dengan teknik simpul yang mudah diikuti pemula.",
            materi = listOf(
                "Teknik simpul dasar macrame",
                "Memilih tali dan bahan yang tepat",
                "Merangkai tas dari awal sampai selesai"
            ),
            kurikulum = listOf(
                "Modul 1: Pengenalan Alat dan Bahan",
                "Modul 2: Simpul Dasar Macrame",
                "Modul 3: Merangkai Badan Tas",
                "Modul 4: Finishing dan Tali Tas"
            )
        ),
        Kelas(
            id = 2,
            judul = "Food Photography Pakai HP",
            kreator = "Chef Adrian",
            kategori = "Kuliner",
            harga = "Rp 99.000",
            rating = 4.8,
            jumlahUlasan = 860,
            durasi = "1j 45m",
            gambarUrl = "https://picsum.photos/seed/food/600/400",
            tentang = "Ambil foto makanan yang menggugah selera hanya dengan kamera HP, tanpa alat mahal.",
            materi = listOf(
                "Mengatur pencahayaan alami",
                "Komposisi dan sudut pengambilan",
                "Mengedit foto makanan di HP"
            ),
            kurikulum = listOf(
                "Modul 1: Dasar Foto Makanan",
                "Modul 2: Cahaya dan Warna",
                "Modul 3: Styling Makanan",
                "Modul 4: Editing Cepat"
            )
        ),
        Kelas(
            id = 3,
            judul = "Dasar Lettering iPad & Procreate",
            kreator = "Dewi Nurhaliza",
            kategori = "Desain",
            harga = "Rp 79.000",
            rating = 4.9,
            jumlahUlasan = 2100,
            durasi = "3j 10m",
            gambarUrl = "https://picsum.photos/seed/lettering/600/400",
            tentang = "Kenali dasar lettering digital dan buat tulisan tangan yang indah menggunakan iPad dan Procreate.",
            materi = listOf(
                "Mengenal kuas dan kanvas Procreate",
                "Bentuk huruf dan ritme tulisan",
                "Membuat karya lettering pertama"
            ),
            kurikulum = listOf(
                "Modul 1: Mengenal Procreate",
                "Modul 2: Dasar Bentuk Huruf",
                "Modul 3: Komposisi Lettering",
                "Modul 4: Ekspor dan Berbagi Karya"
            )
        ),
        Kelas(
            id = 4,
            judul = "Dasar Desain Poster untuk Pemula",
            kreator = "Arlo Prasetyo",
            kategori = "Desain",
            harga = "Rp 79.000",
            rating = 4.8,
            jumlahUlasan = 1500,
            durasi = "2j 30m",
            gambarUrl = "https://picsum.photos/seed/poster/600/400",
            tentang = "Pelajari prinsip desain poster, mulai dari tata letak, warna, sampai tipografi.",
            materi = listOf(
                "Prinsip tata letak dan hierarki",
                "Memilih palet warna dan font",
                "Menyiapkan poster siap cetak"
            ),
            kurikulum = listOf(
                "Modul 1: Pengenalan Desain Poster",
                "Modul 2: Warna dan Tipografi",
                "Modul 3: Tata Letak",
                "Modul 4: Menyiapkan File Cetak"
            )
        ),
        Kelas(
            id = 5,
            judul = "Videografi HP Sinematik",
            kreator = "Nadia Kirana",
            kategori = "Videografi",
            harga = "Rp 129.000",
            rating = 4.7,
            jumlahUlasan = 640,
            durasi = "3j 20m",
            gambarUrl = "https://picsum.photos/seed/video/600/400",
            tentang = "Rekam dan edit video bergaya sinematik hanya dengan HP dan aplikasi gratis.",
            materi = listOf(
                "Gerakan kamera yang halus",
                "Pencahayaan dan warna sinematik",
                "Menyusun cerita lewat potongan video"
            ),
            kurikulum = listOf(
                "Modul 1: Persiapan Alat",
                "Modul 2: Teknik Merekam",
                "Modul 3: Editing Dasar",
                "Modul 4: Color Grading"
            )
        ),
        Kelas(
            id = 6,
            judul = "Baking Roti Sourdough",
            kreator = "Chef Adrian",
            kategori = "Kuliner",
            harga = "Rp 110.000",
            rating = 4.8,
            jumlahUlasan = 520,
            durasi = "2j 50m",
            gambarUrl = "https://picsum.photos/seed/bread/600/400",
            tentang = "Buat roti sourdough sendiri di rumah, dari merawat starter sampai dipanggang.",
            materi = listOf(
                "Membuat dan merawat starter",
                "Teknik membentuk adonan",
                "Memanggang sampai kulit renyah"
            ),
            kurikulum = listOf(
                "Modul 1: Mengenal Sourdough",
                "Modul 2: Merawat Starter",
                "Modul 3: Membentuk Adonan",
                "Modul 4: Memanggang"
            )
        ),
        Kelas(
            id = 7,
            judul = "Keramik Clay Mug Estetik",
            kreator = "Mas Budi",
            kategori = "Kriya",
            harga = "Rp 95.000",
            rating = 4.6,
            jumlahUlasan = 310,
            durasi = "2j 05m",
            gambarUrl = "https://picsum.photos/seed/clay/600/400",
            tentang = "Membuat mug dari tanah liat dengan bentuk dan glasir yang estetik, cocok untuk pemula.",
            materi = listOf(
                "Mengenal jenis tanah liat",
                "Teknik membentuk mug",
                "Memberi warna dan glasir"
            ),
            kurikulum = listOf(
                "Modul 1: Bahan dan Alat",
                "Modul 2: Membentuk Mug",
                "Modul 3: Menghaluskan dan Mengeringkan",
                "Modul 4: Glasir dan Finishing"
            )
        ),
        Kelas(
            id = 8,
            judul = "Produksi Musik Lo-fi",
            kreator = "Rani Putri",
            kategori = "Musik",
            harga = "Rp 120.000",
            rating = 4.7,
            jumlahUlasan = 410,
            durasi = "3j 00m",
            gambarUrl = "https://picsum.photos/seed/music/600/400",
            tentang = "Belajar membuat musik lo-fi santai dari nol dengan perangkat lunak yang mudah dipakai.",
            materi = listOf(
                "Menyusun beat dan melodi sederhana",
                "Memberi efek khas lo-fi",
                "Mixing dan menyimpan lagu"
            ),
            kurikulum = listOf(
                "Modul 1: Pengenalan Software Musik",
                "Modul 2: Beat dan Melodi",
                "Modul 3: Efek dan Tekstur",
                "Modul 4: Mixing dan Ekspor"
            )
        )
    )

    fun cariById(id: Int): Kelas? {
        return semua.find { it.id == id }
    }
}