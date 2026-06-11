package com.example.parkeetest.di


import android.app.Application
import androidx.room.Room
import com.example.parkeetest.data.MovieApiService
import com.example.parkeetest.data.MovieDao
import com.example.parkeetest.data.MovieDatabase
import com.example.parkeetest.data.MovieRepositoryImpl
import com.example.parkeetest.domain.MovieRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMovieApiService(): MovieApiService {
        val apiKey = "18eb523186d05f3e7cf2349893490b06"
        val apiKeyInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val originalUrl = originalRequest.url

            val newUrl = originalUrl.newBuilder()
                .addQueryParameter("api_key", apiKey)
                .build()

            val newRequest = originalRequest.newBuilder()
                .url(newUrl)
                .build()

            chain.proceed(newRequest)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(apiKeyInterceptor) // Add the API Key pipeline here
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MovieApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDatabase(app: Application): MovieDatabase {
        return Room.databaseBuilder(app, MovieDatabase::class.java, "movie_db").build()
    }

    @Provides
    @Singleton
    fun provideDao(db: MovieDatabase): MovieDao = db.dao

    @Provides
    @Singleton
    fun provideRepository(api: MovieApiService, dao: MovieDao): MovieRepository {
        return MovieRepositoryImpl(api, dao)
    }
}