package com.example.krealearn.data

import com.example.krealearn.R
import com.example.krealearn.data.model.Kelas

// Katalog kelas KreaLearn (disimpan di aplikasi)
object DataKelas {

    val semua: List<Kelas> = listOf(
        Kelas(
            id = 1,
            judul = "Seni Merajut Tas Macrame Bohemian",
            kreator = "Mbak Siti Nurhaliza",
            kategori = "Kriya",
            level = "Pemula",
            harga = "Rp 89.000",
            hargaCoret = "Rp 120.000",
            diskon = "25% OFF",
            rating = 4.9,
            jumlahUlasan = "1.240",
            jumlahMurid = "3.420",
            durasi = "2j 15m",
            gambar = R.drawable.sampul_macrame,
            tentang = "Pelajari teknik simpul pilin (half knot spiral) langkah demi langkah untuk menciptakan pegangan tas macrame yang kokoh, rapi, dan estetis.",
            materi = listOf(
                "Teknik simpul dasar Square Knot & Spiral Knot secara detail.",
                "Pola anyaman badan tas macrame yang kokoh, rapi, dan berestetika boho chic.",
                "Finishing handle kayu bundar dan tata cara pencucian bahan tali katun alami.",
                "Template pola berformat PDF & akses komunitas tanya-jawab mentor."
            ),
            kurikulum = listOf(
                "Modul 1: Pengenalan Alat & Tali Katun",
                "Modul 2: Latihan Simpul Dasar Knot",
                "Modul 3: Memulai Simpul Spiral & Handle",
                "Modul 4: Memasang Ring & Sambungan",
                "Modul 5: Pola Variasi Berry Knot",
                "Modul 6: Finishing & Tassel Fringe",
                "Modul 7: Quality Control & Perawatan"
            ),
            durasiModul = listOf(10, 14, 12, 15, 11, 13, 10)
        ),
        Kelas(
            id = 2,
            judul = "Food Photography Pakai HP",
            kreator = "Chef Adrian",
            kategori = "Kuliner",
            level = "Pemula",
            harga = "Rp 99.000",
            hargaCoret = "",
            rating = 4.8,
            jumlahUlasan = "860",
            jumlahMurid = "2.150",
            durasi = "1j 45m",
            gambar = R.drawable.sampul_food,
            tentang = "Ambil foto makanan yang menggugah selera hanya dengan kamera HP, tanpa alat mahal.",
            materi = listOf(
                "Mengatur cahaya alami dari jendela supaya makanan tampak segar.",
                "Komposisi flat lay, 45 derajat, dan close up.",
                "Styling properti sederhana dari dapur rumah.",
                "Edit cepat warna foto langsung di HP."
            ),
            kurikulum = listOf(
                "Modul 1: Dasar Foto Makanan",
                "Modul 2: Cahaya & Warna",
                "Modul 3: Styling Makanan",
                "Modul 4: Editing Cepat di HP"
            ),
            durasiModul = listOf(12, 15, 18, 14)
        ),
        Kelas(
            id = 3,
            judul = "Dasar Lettering iPad & Procreate",
            kreator = "Mas Budi",
            kategori = "Lettering",
            level = "Pemula",
            harga = "Rp 79.000",
            hargaCoret = "Rp 99.000",
            diskon = "20% OFF",
            rating = 4.8,
            jumlahUlasan = "2.100",
            jumlahMurid = "4.050",
            durasi = "3j 10m",
            gambar = R.drawable.sampul_lettering,
            tentang = "Kenali dasar lettering digital dan buat tulisan tangan yang indah menggunakan iPad dan Procreate.",
            materi = listOf(
                "Mengenal kuas dan kanvas Procreate.",
                "Bentuk huruf, ketebalan garis, dan ritme tulisan.",
                "Menyusun komposisi kata yang seimbang.",
                "Mengekspor karya untuk stiker dan media sosial."
            ),
            kurikulum = listOf(
                "Modul 1: Mengenal Procreate",
                "Modul 2: Dasar Bentuk Huruf",
                "Modul 3: Komposisi Lettering",
                "Modul 4: Warna & Tekstur",
                "Modul 5: Ekspor & Berbagi Karya"
            ),
            durasiModul = listOf(12, 16, 14, 13, 10)
        ),
        Kelas(
            id = 4,
            judul = "Dasar Desain Poster untuk Pemula",
            kreator = "Aris Prasetyo",
            kategori = "Desain Grafis",
            level = "Pemula",
            harga = "Rp 79.000",
            hargaCoret = "Rp 119.000",
            diskon = "Diskon 33%",
            rating = 4.9,
            jumlahUlasan = "1.450",
            jumlahMurid = "2.850",
            durasi = "2j 15m",
            gambar = R.drawable.sampul_poster,
            tentang = "Pelajari prinsip desain poster, mulai dari tata letak, warna, sampai tipografi.",
            materi = listOf(
                "Prinsip komposisi dan hierarki visual pada poster.",
                "Memilih palet warna dan pasangan font yang mudah dibaca.",
                "Menyusun grid dan layout kanvas dari template kosong.",
                "Menyiapkan file siap cetak dan siap unggah ke media sosial."
            ),
            kurikulum = listOf(
                "Modul 1: Pengenalan Komposisi & Visual Hierarchy",
                "Modul 2: Memilih Palet Warna & Psikologi Warna",
                "Modul 3: Tipografi Poster: Font Pairing & Legibility",
                "Modul 4: Eksplorasi Grid & Layouting Kanvas",
                "Modul 5: Menyiapkan Aset & Ilustrasi Vektor",
                "Modul 6: Studi Kasus: Mendesain Poster Acara Seni",
                "Modul 7: Proyek Akhir: Ekspor Cetak & Media Sosial"
            ),
            durasiModul = listOf(12, 18, 15, 20, 22, 25, 15)
        ),
        Kelas(
            id = 5,
            judul = "Videografi HP Sinematik",
            kreator = "Dimas Film",
            kategori = "Videografi",
            level = "Menengah",
            harga = "Rp 99.000",
            hargaCoret = "",
            rating = 4.9,
            jumlahUlasan = "640",
            jumlahMurid = "1.980",
            durasi = "3j 20m",
            gambar = R.drawable.sampul_video,
            tentang = "Rekam dan edit video bergaya sinematik hanya dengan HP dan aplikasi gratis.",
            materi = listOf(
                "Gerakan kamera yang halus tanpa gimbal.",
                "Pencahayaan dan color grading sinematik.",
                "Menyusun cerita lewat potongan video.",
                "Membuat Reels yang menarik penonton."
            ),
            kurikulum = listOf(
                "Modul 1: Persiapan Alat",
                "Modul 2: Teknik Merekam",
                "Modul 3: Editing Dasar di CapCut",
                "Modul 4: Color Grading"
            ),
            durasiModul = listOf(12, 18, 20, 15)
        ),
        Kelas(
            id = 6,
            judul = "Baking Roti Sourdough",
            kreator = "Chef Rian",
            kategori = "Kuliner",
            level = "Pemula",
            harga = "Rp 120.000",
            hargaCoret = "",
            rating = 4.7,
            jumlahUlasan = "520",
            jumlahMurid = "1.320",
            durasi = "2j 50m",
            gambar = R.drawable.sampul_roti,
            tentang = "Buat roti sourdough sendiri di rumah, dari merawat starter sampai dipanggang.",
            materi = listOf(
                "Membuat dan merawat starter alami.",
                "Teknik stretch and fold adonan.",
                "Membentuk dan memberi motif roti.",
                "Memanggang sampai kulit renyah."
            ),
            kurikulum = listOf(
                "Modul 1: Mengenal Sourdough",
                "Modul 2: Merawat Starter",
                "Modul 3: Membentuk Adonan",
                "Modul 4: Memanggang Roti"
            ),
            durasiModul = listOf(10, 14, 16, 15)
        ),
        Kelas(
            id = 7,
            judul = "Keramik Clay Mug Estetik",
            kreator = "Bimo Crafty",
            kategori = "Kriya",
            level = "Menengah",
            harga = "Rp 115.000",
            hargaCoret = "",
            rating = 4.9,
            jumlahUlasan = "310",
            jumlahMurid = "890",
            durasi = "2j 05m",
            gambar = R.drawable.sampul_mug,
            tentang = "Membuat mug dari tanah liat dengan bentuk dan glasir yang estetik, cocok untuk dijual.",
            materi = listOf(
                "Mengenal jenis tanah liat dan alatnya.",
                "Teknik pinch dan slab untuk badan mug.",
                "Membuat pegangan yang kuat.",
                "Memberi warna dan glasir."
            ),
            kurikulum = listOf(
                "Modul 1: Bahan & Alat",
                "Modul 2: Membentuk Mug",
                "Modul 3: Pegangan & Pengeringan",
                "Modul 4: Glasir & Finishing"
            ),
            durasiModul = listOf(10, 16, 14, 12)
        ),
        Kelas(
            id = 8,
            judul = "Produksi Musik Lo-fi di HP",
            kreator = "Rani Putri",
            kategori = "Musik",
            level = "Menengah",
            harga = "Rp 110.000",
            hargaCoret = "Rp 140.000",
            diskon = "20% OFF",
            rating = 4.7,
            jumlahUlasan = "410",
            jumlahMurid = "760",
            durasi = "3j 00m",
            gambar = R.drawable.sampul_musik,
            tentang = "Belajar membuat musik lo-fi santai dari nol dengan aplikasi yang mudah dipakai.",
            materi = listOf(
                "Menyusun beat dan melodi sederhana.",
                "Memberi efek khas lo-fi.",
                "Mixing agar suara seimbang.",
                "Mengekspor dan membagikan lagu."
            ),
            kurikulum = listOf(
                "Modul 1: Pengenalan Aplikasi Musik",
                "Modul 2: Beat & Melodi",
                "Modul 3: Efek & Tekstur",
                "Modul 4: Mixing & Ekspor"
            ),
            durasiModul = listOf(12, 18, 15, 14)
        ),
        Kelas(
            id = 9,
            judul = "Lettering Cantik dengan Brush Pen",
            kreator = "Dewi Nurhaliza",
            kategori = "Lettering",
            level = "Pemula",
            harga = "Rp 65.000",
            hargaCoret = "",
            rating = 4.8,
            jumlahUlasan = "720",
            jumlahMurid = "2.300",
            durasi = "1j 40m",
            gambar = R.drawable.sampul_brush,
            tentang = "Tulisan tangan cantik dengan brush pen untuk jurnal, kartu ucapan, dan hampers.",
            materi = listOf(
                "Mengatur tekanan brush pen untuk garis tebal-tipis.",
                "Latihan huruf kecil dan huruf besar.",
                "Menyambung huruf menjadi kata.",
                "Dekorasi sederhana di sekitar tulisan."
            ),
            kurikulum = listOf(
                "Modul 1: Mengenal Brush Pen",
                "Modul 2: Latihan Garis Dasar",
                "Modul 3: Huruf & Kata",
                "Modul 4: Dekorasi Kartu"
            ),
            durasiModul = listOf(8, 12, 14, 10)
        ),
        Kelas(
            id = 10,
            judul = "Desain Maskot Vektor",
            kreator = "Nadia Kirana",
            kategori = "Desain Grafis",
            level = "Pemula",
            harga = "Rp 75.000",
            hargaCoret = "",
            rating = 4.8,
            jumlahUlasan = "380",
            jumlahMurid = "940",
            durasi = "2j 20m",
            gambar = R.drawable.sampul_maskot,
            tentang = "Rancang maskot lucu berbasis vektor untuk brand UMKM dan konten media sosial.",
            materi = listOf(
                "Menemukan karakter maskot dari nilai brand.",
                "Sketsa bentuk dasar dan ekspresi.",
                "Mengubah sketsa menjadi vektor rapi.",
                "Membuat variasi pose dan stiker."
            ),
            kurikulum = listOf(
                "Modul 1: Riset Karakter",
                "Modul 2: Sketsa Bentuk Dasar",
                "Modul 3: Vektorisasi",
                "Modul 4: Variasi Pose & Stiker"
            ),
            durasiModul = listOf(10, 15, 18, 14)
        )
    )

    fun cariById(id: Int): Kelas? {
        return semua.find { it.id == id }
    }
}
