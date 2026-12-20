package com.example.krealearn.data.model

import com.google.gson.annotations.SerializedName

data class Pengguna(
    val id: Long,
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)
