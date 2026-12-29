package io.github.tanushri18.useby.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.tanushri18.useby.BuildConfig
import io.github.tanushri18.useby.data.OpenFoodFactsApi
import io.github.tanushri18.useby.data.UseByDatabase
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): UseByDatabase =
        Room.databaseBuilder(context, UseByDatabase::class.java, "useby.db").build()

    @Provides
    fun pantryDao(database: UseByDatabase) = database.pantryDao()

    @Provides
    fun productDao(database: UseByDatabase) = database.productDao()

    @Provides
    @Singleton
    fun openFoodFacts(): OpenFoodFactsApi {
        // Open Food Facts asks every app to say who it is.
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "UseBy/${BuildConfig.VERSION_NAME} (Android)")
                        .build(),
                )
            }
            .build()
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl(OpenFoodFactsApi.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(OpenFoodFactsApi::class.java)
    }
}
