package com.example.krealearn.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorit")
data class FavoritEntity(
    @PrimaryKey
    val kelasId: Int
)
