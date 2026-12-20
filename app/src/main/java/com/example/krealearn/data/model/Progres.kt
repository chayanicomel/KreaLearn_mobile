package com.example.krealearn.data.model

import com.google.gson.annotations.SerializedName

data class Progres(
    val id: Long,
    val email: String,
    @SerializedName("kelas_id")
    val kelasId: Int,
    @SerializedName("modul_selesai")
    val modulSelesai: Int,
    @SerializedName("created_at")
    val createdAt: String? = null
)
