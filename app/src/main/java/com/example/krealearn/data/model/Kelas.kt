package com.example.krealearn.data.model

data class Kelas(
    val id: Int,
    val judul: String,
    val kreator: String,
    val kategori: String,
    val level: String,
    val harga: String,
    val hargaCoret: String,
    val rating: Double,
    val jumlahUlasan: String,
    val jumlahMurid: String,
    val durasi: String,
    val gambar: Int,              // gambar sampul di res/drawable
    val tentang: String,
    val materi: List<String>,     // "Yang Akan Dipelajari"
    val kurikulum: List<String>,  // judul tiap modul
    val durasiModul: List<Int>,   // durasi tiap modul (menit)
    val diskon: String = ""       // label promo, contoh "25% OFF"
)
