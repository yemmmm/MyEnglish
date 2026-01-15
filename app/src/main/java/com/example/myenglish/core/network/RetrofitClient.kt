package com.example.myenglish.core.network

import com.example.myenglish.core.network.api.AuthApi
import com.example.myenglish.core.network.api.ProgressApi
import com.example.myenglish.core.network.api.WordsApi
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit客户端工厂
 */
object RetrofitClient {

    // TODO: 从配置文件读取API基础URL
    private const val BASE_URL = "http://10.0.2.2:5000/"  // Android模拟器访问localhost

    private var authToken: String? = null

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        authToken?.let {
            val requestBuilder = originalRequest.newBuilder()
                .header("Authorization", "Bearer $it")
                .method(originalRequest.method, originalRequest.body)
            chain.proceed(requestBuilder.build())
        } ?: chain.proceed(originalRequest)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(authInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    /**
     * 设置认证Token
     */
    fun setAuthToken(token: String?) {
        authToken = token
    }

    /**
     * 获取当前认证Token
     */
    fun getAuthToken(): String? = authToken

    /**
     * 创建AuthApi实例
     */
    fun createAuthApi(): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    /**
     * 创建WordsApi实例
     */
    fun createWordsApi(): WordsApi {
        return retrofit.create(WordsApi::class.java)
    }

    /**
     * 创建ProgressApi实例
     */
    fun createProgressApi(): ProgressApi {
        return retrofit.create(ProgressApi::class.java)
    }
}
