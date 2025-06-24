package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.data.network.api.ImagaApiService
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ImagaRetrofitInstance {
    private const val BASE_URL = "https://api.imagga.com/"
    private const val API_KEY = "acc_e0da001a3c14c26"
    private const val API_SECRET = "b557400bbe118c7101d3797027787d7a"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val authInterceptor = okhttp3.Interceptor { chain ->
        val credential = Credentials.basic(API_KEY, API_SECRET)
        val request = chain.request().newBuilder()
            .addHeader("Authorization", credential)
            .build()
        chain.proceed(request)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ImagaApiService = retrofit.create(ImagaApiService::class.java)

    fun getApiKey(): String = API_KEY
    fun getApiSecret(): String = API_SECRET
}