package com.example.krealearn.data.model

data class Soal(
    val pertanyaan: String,
    val pilihan: List<String>,
    val jawaban: Int // index pilihan yang benar (0-3)
)
