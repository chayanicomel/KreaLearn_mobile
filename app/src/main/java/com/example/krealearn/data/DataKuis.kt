package com.example.krealearn.data

import com.example.krealearn.data.model.Soal

object DataKuis {

    val soal: List<Soal> = listOf(
        Soal(
            "Apa langkah pertama sebelum mulai membuat sebuah karya kreatif?",
            listOf(
                "Langsung mengerjakan tanpa rencana",
                "Menyiapkan alat, bahan, dan referensi",
                "Membeli alat paling mahal",
                "Menunggu ide datang sendiri"
            ),
            1
        ),
        Soal(
            "Kenapa latihan teknik dasar penting untuk pemula?",
            listOf(
                "Supaya hasil karya rapi dan konsisten",
                "Karena teknik dasar tidak dipakai lagi",
                "Hanya untuk mengisi waktu",
                "Supaya cepat bosan"
            ),
            0
        ),
        Soal(
            "Cahaya seperti apa yang paling disarankan untuk memotret karya?",
            listOf(
                "Lampu sorot langsung dari depan",
                "Ruangan gelap tanpa cahaya",
                "Cahaya alami yang lembut dari jendela",
                "Flash kamera HP"
            ),
            2
        ),
        Soal(
            "Apa manfaat mengikuti kurikulum modul secara berurutan?",
            listOf(
                "Tidak ada manfaatnya",
                "Supaya bisa melewati materi sulit",
                "Supaya sertifikat terbit lebih cepat",
                "Materi dipahami bertahap dari dasar sampai mahir"
            ),
            3
        ),
        Soal(
            "Cara terbaik membagikan hasil karya agar dikenal banyak orang adalah...",
            listOf(
                "Mengunggahnya ke media sosial dengan deskripsi yang jelas",
                "Menyimpannya di dalam laci",
                "Menghapus karya yang belum sempurna",
                "Menunggu orang lain bertanya"
            ),
            0
        )
    )
}
