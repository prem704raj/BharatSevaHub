package com.bharatseva.hub.di

import android.content.Context
import androidx.room.Room
import com.bharatseva.hub.data.CatalogApi
import com.bharatseva.hub.data.CatalogDao
import com.bharatseva.hub.data.CatalogDatabase
import com.bharatseva.hub.data.CatalogResponseLimit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CatalogDatabase =
        Room.databaseBuilder(context, CatalogDatabase::class.java, "bharatseva_catalog.db")
            .fallbackToDestructiveMigration().build()

    @Provides fun provideDao(database: CatalogDatabase): CatalogDao = database.dao()

    @Provides @Singleton fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    @Provides @Singleton
    fun provideApi(json: Json): CatalogApi {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val response = chain.proceed(chain.request())
                response.body?.let { response.newBuilder().body(CatalogResponseLimit.apply(it)).build() } ?: response
            }
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
        return Retrofit.Builder()
            .baseUrl("https://raw.githubusercontent.com/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build().create(CatalogApi::class.java)
    }
}
