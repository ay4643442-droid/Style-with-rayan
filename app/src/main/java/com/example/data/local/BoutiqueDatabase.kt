package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [ProductEntity::class, CartItemEntity::class, OrderEntity::class],
  version = 1,
  exportSchema = false,
)
@TypeConverters(BoutiqueConverters::class)
abstract class BoutiqueDatabase : RoomDatabase() {
  abstract fun boutiqueDao(): BoutiqueDao

  companion object {
    @Volatile private var INSTANCE: BoutiqueDatabase? = null

    fun getInstance(context: Context): BoutiqueDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                BoutiqueDatabase::class.java,
                "style_with_rayan_boutique.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
