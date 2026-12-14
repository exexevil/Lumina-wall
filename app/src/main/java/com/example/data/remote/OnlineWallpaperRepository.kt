package com.example.data.remote

import android.net.Uri
import com.example.core.OnlineCategory
import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
import com.example.data.db.CachedOnlineDao
import com.example.data.db.CachedOnlineEntity
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class WallhavenThumbsDto(
  @Json(name = "large") val large: String = "",
  @Json(name = "original") val original: String = "",
  @Json(name = "small") val small: String = "",
)

@JsonClass(generateAdapter = true)
data class WallhavenPhotoDto(
  @Json(name = "id") val id: String,
  @Json(name = "url") val url: String = "",
  @Json(name = "source") val source: String = "",
  @Json(name = "category") val category: String = "general",
  @Json(name = "dimension_x") val dimensionX: Int = 0,
  @Json(name = "dimension_y") val dimensionY: Int = 0,
  @Json(name = "file_size") val fileSize: Long = 0L,
  @Json(name = "file_type") val fileType: String = "image/jpeg",
  @Json(name = "path") val path: String,
  @Json(name = "thumbs") val thumbs: WallhavenThumbsDto = WallhavenThumbsDto(),
)

@JsonClass(generateAdapter = true)
data class WallhavenMetaDto(
  @Json(name = "current_page") val currentPage: Int = 1,
  @Json(name = "last_page") val lastPage: Int = 1,
)

@JsonClass(generateAdapter = true)
data class WallhavenSearchResponse(
  @Json(name = "data") val data: List<WallhavenPhotoDto> = emptyList(),
  @Json(name = "meta") val meta: WallhavenMetaDto = WallhavenMetaDto(),
)

@JsonClass(generateAdapter = true)
data class PicsumPhotoDto(
  @Json(name = "id") val id: String,
  @Json(name = "author") val author: String,
  @Json(name = "width") val width: Int,
  @Json(name = "height") val height: Int,
  @Json(name = "url") val url: String,
  @Json(name = "download_url") val downloadUrl: String,
)

interface WallhavenApi {
  @GET("api/v1/search")
  suspend fun searchWallpapers(
    @Query("q") query: String? = null,
    @Query("categories") categories: String = "100",
    @Query("purity") purity: String = "100",
    @Query("sorting") sorting: String = "toplist",
    @Query("page") page: Int = 1,
  ): WallhavenSearchResponse
}

interface PicsumApi {
  @GET("v2/list")
  suspend fun listPhotos(
    @Query("page") page: Int,
    @Query("limit") limit: Int = 24,
  ): List<PicsumPhotoDto>
}

data class OnlineFetchResult(
  val items: List<WallpaperItem>,
  val hasMore: Boolean,
  val isFromCache: Boolean = false,
)

class OnlineWallpaperRepository(
  private val cachedOnlineDao: CachedOnlineDao? = null,
) {
  private val okHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .addInterceptor { chain ->
        val request =
          chain.request().newBuilder().header("User-Agent", "LuminaWall/1.1 (Android)").build()
        chain.proceed(request)
      }
      .build()

  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  private val wallhavenApi: WallhavenApi =
    Retrofit.Builder()
      .baseUrl("https://wallhaven.cc/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(WallhavenApi::class.java)

  private val picsumApi: PicsumApi =
    Retrofit.Builder()
      .baseUrl("https://picsum.photos/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(PicsumApi::class.java)

  suspend fun fetchWallpapers(
    query: String,
    category: OnlineCategory,
    page: Int,
  ): Result<OnlineFetchResult> =
    withContext(Dispatchers.IO) {
      val trimmedQuery = query.trim()
      val effectiveQuery =
        when {
          trimmedQuery.isNotEmpty() && category != OnlineCategory.ALL ->
            "${category.query} $trimmedQuery"
          trimmedQuery.isNotEmpty() -> trimmedQuery
          category != OnlineCategory.ALL -> category.query
          else -> null
        }

      val sorting = if (effectiveQuery != null) "relevance" else "toplist"
      val cacheKey = "${category.name}_${trimmedQuery.lowercase()}"

      val primaryAttempt = runCatching {
        val response =
          wallhavenApi.searchWallpapers(
            query = effectiveQuery,
            sorting = sorting,
            page = page,
          )
        val items =
          response.data.map { dto ->
            val hostAttribution =
              dto.source
                .takeIf { it.startsWith("http") }
                ?.let { runCatching { Uri.parse(it).host?.removePrefix("www.") }.getOrNull() }
            val subtitle = hostAttribution ?: "Wallhaven • ${dto.category}"
            WallpaperItem(
              id = "wh_${dto.id}",
              uriString = dto.path,
              thumbnailUriString = dto.thumbs.large.ifEmpty { dto.path },
              title = "Wallpaper #${dto.id.uppercase()}",
              subtitle = subtitle,
              width = dto.dimensionX,
              height = dto.dimensionY,
              sizeBytes = dto.fileSize,
              mimeType = dto.fileType,
              source = WallpaperSource.ONLINE,
              attributionUrl = dto.source.ifBlank { dto.url },
            )
          }
        if (page == 1 && items.isNotEmpty() && cachedOnlineDao != null) {
          cachedOnlineDao.clearCategory(cacheKey)
          cachedOnlineDao.insertAll(
            items.map { item ->
              CachedOnlineEntity(
                id = item.id,
                categoryKey = cacheKey,
                uriString = item.uriString,
                thumbnailUriString = item.thumbnailUriString,
                title = item.title,
                subtitle = item.subtitle,
                width = item.width,
                height = item.height,
                sizeBytes = item.sizeBytes,
                mimeType = item.mimeType,
                attributionUrl = item.attributionUrl,
              )
            }
          )
        }
        OnlineFetchResult(
          items = items,
          hasMore = response.meta.currentPage < response.meta.lastPage,
          isFromCache = false,
        )
      }

      if (primaryAttempt.isSuccess) return@withContext primaryAttempt

      // Fallback to Picsum Photos when browsing general photography
      if (effectiveQuery == null) {
        val picsumAttempt = runCatching {
          val items =
            picsumApi.listPhotos(page = page, limit = 24).map { dto ->
              WallpaperItem(
                id = "online_${dto.id}",
                uriString = "https://picsum.photos/id/${dto.id}/1440/2560",
                thumbnailUriString = "https://picsum.photos/id/${dto.id}/540/900",
                title = "Shot #${dto.id}",
                subtitle = dto.author,
                width = dto.width,
                height = dto.height,
                source = WallpaperSource.ONLINE,
                attributionUrl = dto.url,
              )
            }
          if (page == 1 && items.isNotEmpty() && cachedOnlineDao != null) {
            cachedOnlineDao.clearCategory(cacheKey)
            cachedOnlineDao.insertAll(
              items.map { item ->
                CachedOnlineEntity(
                  id = item.id,
                  categoryKey = cacheKey,
                  uriString = item.uriString,
                  thumbnailUriString = item.thumbnailUriString,
                  title = item.title,
                  subtitle = item.subtitle,
                  width = item.width,
                  height = item.height,
                  sizeBytes = item.sizeBytes,
                  mimeType = item.mimeType,
                  attributionUrl = item.attributionUrl,
                )
              }
            )
          }
          OnlineFetchResult(items = items, hasMore = items.isNotEmpty(), isFromCache = false)
        }
        if (picsumAttempt.isSuccess) return@withContext picsumAttempt
      }

      // Offline cache fallback for previously loaded content
      if (page == 1 && cachedOnlineDao != null) {
        val cached = cachedOnlineDao.getByCategory(cacheKey)
        if (cached.isNotEmpty()) {
          return@withContext Result.success(
            OnlineFetchResult(
              items =
                cached.map { c ->
                  WallpaperItem(
                    id = c.id,
                    uriString = c.uriString,
                    thumbnailUriString = c.thumbnailUriString,
                    title = c.title,
                    subtitle = c.subtitle,
                    width = c.width,
                    height = c.height,
                    sizeBytes = c.sizeBytes,
                    mimeType = c.mimeType,
                    source = WallpaperSource.ONLINE,
                    attributionUrl = c.attributionUrl,
                  )
                },
              hasMore = false,
              isFromCache = true,
            )
          )
        }
      }

      primaryAttempt
    }
}
