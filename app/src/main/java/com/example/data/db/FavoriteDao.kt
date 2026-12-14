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

@Dao
interface CachedOnlineDao {
  @Query("SELECT * FROM cached_online WHERE categoryKey = :categoryKey ORDER BY cachedAtMillis ASC")
  suspend fun getByCategory(categoryKey: String): List<CachedOnlineEntity>

  @Query("DELETE FROM cached_online WHERE categoryKey = :categoryKey")
  suspend fun clearCategory(categoryKey: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<CachedOnlineEntity>)
}

@Dao
interface RecentlyViewedDao {
  @Query("SELECT * FROM recently_viewed ORDER BY viewedAtMillis DESC LIMIT 20")
  fun observeRecent(): Flow<List<RecentlyViewedEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: RecentlyViewedEntity)

  @Query(
    "DELETE FROM recently_viewed WHERE id NOT IN (SELECT id FROM recently_viewed ORDER BY viewedAtMillis DESC LIMIT 20)"
  )
  suspend fun trimToLimit()
}
