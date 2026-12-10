package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities =
    [
      PartEntity::class,
      PartCompatibilityEntity::class,
      SupplierOfferEntity::class,
      ReviewEntity::class,
      SavedVehicleEntity::class,
      CartItemEntity::class,
      OrderEntity::class,
    ],
  version = 2,
  exportSchema = false,
)
abstract class AutoPartDatabase : RoomDatabase() {
  abstract fun autoPartDao(): AutoPartDao

  companion object {
    @Volatile private var INSTANCE: AutoPartDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE parts ADD COLUMN conditionTag TEXT NOT NULL DEFAULT 'New'"
          )
          db.execSQL(
            "ALTER TABLE orders ADD COLUMN commissionRatePercent REAL NOT NULL DEFAULT 5.0"
          )
          db.execSQL(
            "ALTER TABLE orders ADD COLUMN commissionEarned REAL NOT NULL DEFAULT 0.0"
          )
          db.execSQL(
            "ALTER TABLE orders ADD COLUMN estimatedArrival TEXT NOT NULL DEFAULT ''"
          )
        }
      }

    fun getInstance(context: Context): AutoPartDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                AutoPartDatabase::class.java,
                "auto_part_database",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
