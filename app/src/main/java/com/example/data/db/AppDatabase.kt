package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [FavoriteEntity::class, CachedOnlineEntity::class, RecentlyViewedEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun favoriteDao(): FavoriteDao

  abstract fun cachedOnlineDao(): CachedOnlineDao

  abstract fun recentlyViewedDao(): RecentlyViewedDao

  companion object {
    @Volatile private var instance: AppDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE favorites ADD COLUMN attributionUrl TEXT NOT NULL DEFAULT ''"
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cached_online` (
              `id` TEXT NOT NULL,
              `categoryKey` TEXT NOT NULL,
              `uriString` TEXT NOT NULL,
              `thumbnailUriString` TEXT NOT NULL,
              `title` TEXT NOT NULL,
              `subtitle` TEXT NOT NULL,
              `width` INTEGER NOT NULL,
              `height` INTEGER NOT NULL,
              `sizeBytes` INTEGER NOT NULL,
              `mimeType` TEXT NOT NULL,
              `attributionUrl` TEXT NOT NULL,
              `cachedAtMillis` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `recently_viewed` (
              `id` TEXT NOT NULL,
              `uriString` TEXT NOT NULL,
              `thumbnailUriString` TEXT NOT NULL,
              `title` TEXT NOT NULL,
              `subtitle` TEXT NOT NULL,
              `width` INTEGER NOT NULL,
              `height` INTEGER NOT NULL,
              `sizeBytes` INTEGER NOT NULL,
              `mimeType` TEXT NOT NULL,
              `source` TEXT NOT NULL,
              `attributionUrl` TEXT NOT NULL,
              `viewedAtMillis` INTEGER NOT NULL,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
        }
      }

    fun getInstance(context: Context): AppDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "lumina_wallpapers.db",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
              .also { instance = it }
        }
    }
  }
}
