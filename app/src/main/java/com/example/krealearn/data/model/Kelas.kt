package com.example.krealearn.data.model

data class Kelas(
    val id: Int,
    val judul: String,
    val kreator: String,
    val kategori: String,
    val harga: String,
    val rating: Double,
    val jumlahUlasan: Int,
    val durasi: String,
    val gambarUrl: String,
    val tentang: String,
    val materi: List<String>,
    val kurikulum: List<String>
)