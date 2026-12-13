package com.example.tripy.di

import com.example.tripy.BuildConfig
import com.example.tripy.data.remote.ApiKeyInterceptor
import com.example.tripy.data.remote.TRIPY_USER_AGENT
import com.example.tripy.data.remote.UserAgentInterceptor
import com.example.tripy.data.remote.restcountries.RestCountriesApi
import com.example.tripy.data.remote.wikipedia.WikipediaApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(UserAgentInterceptor(TRIPY_USER_AGENT))
        .addInterceptor(
            ApiKeyInterceptor(
                host = RestCountriesApi.BASE_URL.toHttpUrl().host,
                apiKey = BuildConfig.RESTCOUNTRIES_API_KEY,
            ),
        )
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            }
        }
        .build()

    @Provides
    @Singleton
    fun provideRestCountriesApi(client: OkHttpClient): RestCountriesApi = Retrofit.Builder()
        .baseUrl(RestCountriesApi.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RestCountriesApi::class.java)

    @Provides
    @Singleton
    fun provideWikipediaApi(client: OkHttpClient): WikipediaApi = Retrofit.Builder()
        .baseUrl(WikipediaApi.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WikipediaApi::class.java)

    @Provides
    fun provideClock(): Clock = Clock.systemDefaultZone()
}
