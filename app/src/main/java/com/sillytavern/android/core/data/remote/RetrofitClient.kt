package com.sillytavern.android.core.data.remote

import com.sillytavern.android.core.data.remote.api.OpenAIApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val DEFAULT_BASE_URL = "https://api.openai.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var retrofit: Retrofit? = null

    @Volatile
    private var currentBaseUrl: String = DEFAULT_BASE_URL

    fun getOpenAIApi(baseUrl: String = DEFAULT_BASE_URL): OpenAIApi {
        return retrofit?.let {
            if (baseUrl == currentBaseUrl) it else null
        } ?: synchronized(this) {
            if (baseUrl != currentBaseUrl || retrofit == null) {
                currentBaseUrl = baseUrl
                retrofit = Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            retrofit!!
        }.create(OpenAIApi::class.java)
    }
}
