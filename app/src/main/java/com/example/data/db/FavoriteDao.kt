package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
  @Query("SELECT * FROM favorites ORDER BY favoritedAtMillis DESC")
  fun observeAllFavorites(): Flow<List<FavoriteEntity>>

  @Query("SELECT id FROM favorites")
  fun observeFavoriteIds(): Flow<List<String>>

  @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
  suspend fun isFavorite(id: String): Boolean

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: FavoriteEntity)

  @Query("DELETE FROM favorites WHERE id = :id")
  suspend fun deleteById(id: String)
}
