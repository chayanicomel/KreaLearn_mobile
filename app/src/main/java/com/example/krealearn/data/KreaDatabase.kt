package com.example.krealearn.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.krealearn.data.dao.FavoritDao
import com.example.krealearn.data.entity.FavoritEntity

// Room dipakai untuk menyimpan Kelas Favorit di HP (offline)
@Database(
    entities = [FavoritEntity::class],
    version = 4,
    exportSchema = false
)
abstract class KreaDatabase : RoomDatabase() {
    abstract fun favoritDao(): FavoritDao

    companion object {
        @Volatile
        private var INSTANCE: KreaDatabase? = null

        fun getInstance(context: Context): KreaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KreaDatabase::class.java,
                    "krealearn_database"
                )
                    // struktur berubah -> database lama dihapus lalu dibuat ulang
                    .fallbackToDestructiveMigration(true)
                    .build().also { INSTANCE = it }
            }
    }
}
