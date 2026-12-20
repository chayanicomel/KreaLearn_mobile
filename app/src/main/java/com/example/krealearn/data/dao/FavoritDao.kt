package com.example.krealearn.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.krealearn.data.entity.FavoritEntity

@Dao
interface FavoritDao {
    @Query("SELECT kelasId FROM favorit")
    suspend fun semuaId(): List<Int>

    @Insert
    suspend fun tambah(favorit: FavoritEntity)

    @Query("DELETE FROM favorit WHERE kelasId = :kelasId")
    suspend fun hapus(kelasId: Int)
}
