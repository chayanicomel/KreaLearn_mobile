package com.example.krealearn.data.model

import com.google.gson.annotations.SerializedName

data class KelasKreator(
    val id: Long,
    @SerializedName("email_kreator")
    val emailKreator: String,
    val judul: String,
    val kategori: String,
    val deskripsi: String,
    val harga: String,
    val modul: String,   // daftar modul, dipisah baris baru (\n)
    val status: String,  // "Draf" atau "Aktif"
    @SerializedName("created_at")
    val createdAt: String? = null
)
