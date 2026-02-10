package com.imagegenerator.data.api

import com.imagegenerator.BuildConfig
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit客户端配置
 */
object RetrofitClient {

    private const val BASE_URL = "https://api.tu-zi.com/v1/"

    /**
     * 创建OkHttpClient
     */
    fun createOkHttpClient(apiToken: String?): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        // 添加Authorization拦截器
        if (apiToken != null) {
            builder.addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .header("Authorization", "Bearer $apiToken")
                    .method(original.method, original.body)
                chain.proceed(requestBuilder.build())
            }
        }

        // 添加日志拦截器（仅Debug模式）
        if (BuildConfig.DEBUG) {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            builder.addInterceptor(loggingInterceptor)
        }

        return builder.build()
    }

    /**
     * 创建Retrofit实例
     */
    fun createRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * 创建API服务
     */
    fun createApiService(apiToken: String?): VideoApiService {
        val okHttpClient = createOkHttpClient(apiToken)
        val retrofit = createRetrofit(okHttpClient)
        return retrofit.create(VideoApiService::class.java)
    }
}
