package com.example.data.remote

import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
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
data class PicsumPhotoDto(
  @Json(name = "id") val id: String,
  @Json(name = "author") val author: String,
  @Json(name = "width") val width: Int,
  @Json(name = "height") val height: Int,
  @Json(name = "url") val url: String,
  @Json(name = "download_url") val downloadUrl: String,
)

interface PicsumApi {
  @GET("v2/list")
  suspend fun listPhotos(
    @Query("page") page: Int,
    @Query("limit") limit: Int = 24,
  ): List<PicsumPhotoDto>
}

class OnlineWallpaperRepository {
  private val okHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .build()

  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  private val api: PicsumApi =
    Retrofit.Builder()
      .baseUrl("https://picsum.photos/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(PicsumApi::class.java)

  suspend fun fetchPage(page: Int, limit: Int = 24): Result<List<WallpaperItem>> =
    withContext(Dispatchers.IO) {
      runCatching {
        api.listPhotos(page = page, limit = limit).map { dto ->
          WallpaperItem(
            id = "online_${dto.id}",
            uriString = "https://picsum.photos/id/${dto.id}/1440/2560",
            thumbnailUriString = "https://picsum.photos/id/${dto.id}/540/900",
            title = "Shot #${dto.id}",
            subtitle = dto.author,
            width = dto.width,
            height = dto.height,
            source = WallpaperSource.ONLINE,
          )
        }
      }
    }
}
