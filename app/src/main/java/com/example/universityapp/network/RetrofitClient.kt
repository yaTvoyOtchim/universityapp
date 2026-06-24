package com.example.universityapp.network

import com.example.universityapp.BuildConfig
import com.example.universityapp.data.session.AuthTokenStore
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val currentToken = AuthTokenStore.accessToken.value
                val requestBuilder = chain.request().newBuilder()

                if (!currentToken.isNullOrBlank()) {
                    requestBuilder.header("Authorization", "Bearer $currentToken")
                }

                val response = chain.proceed(requestBuilder.build())

                if (response.code == 401) {
                    Timber.w("Received 401 — token may be expired")
                }

                response
            }
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor { message -> Timber.tag("OkHttp").d(message) }
                            .apply { level = HttpLoggingInterceptor.Level.BODY }
                    )
                }
            }
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
