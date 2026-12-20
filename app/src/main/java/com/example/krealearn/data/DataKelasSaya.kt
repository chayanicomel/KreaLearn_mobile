package com.example.krealearn.data

import com.example.krealearn.data.api.RetrofitClient
import com.example.krealearn.data.model.Progres

object DataKelasSaya {

    // Data awal untuk akun baru supaya "Kelas Saya" tidak kosong (sesuai design):
    // 3 kelas sedang dipelajari dan 2 kelas sudah selesai.
    // pasangan (id kelas, jumlah modul selesai)
    private val dataAwal = listOf(3 to 3, 1 to 2, 5 to 1, 4 to 4, 6 to 4)

    suspend fun isiDataAwal(email: String) {
        val api = RetrofitClient.service
        val sudahAda = api.getProgres(RetrofitClient.API_KEY, "eq.$email")
        if (sudahAda.isEmpty()) {
            for (data in dataAwal) {
                val body = mapOf(
                    "email" to email,
                    "kelas_id" to data.first.toString(),
                    "modul_selesai" to data.second.toString()
                )
                api.addProgres(RetrofitClient.API_KEY, body)
            }
        }
    }

    // Jumlah modul tiap kelas = jumlah item kurikulum
    fun totalModul(kelasId: Int): Int {
        val kelas = DataKelas.cariById(kelasId)
        return kelas?.kurikulum?.size ?: 1
    }

    fun persen(progres: Progres): Int {
        return progres.modulSelesai * 100 / totalModul(progres.kelasId)
    }

    fun sudahSelesai(progres: Progres): Boolean {
        return progres.modulSelesai >= totalModul(progres.kelasId)
    }
}
