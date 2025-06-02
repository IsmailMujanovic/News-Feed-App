package etf.ri.rma.newsfeedapp.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.net.MalformedURLException
import java.net.URL
import java.util.concurrent.TimeUnit

class InvalidImageURLException(message: String) : Exception(message)

interface ImaggaAPI {
    @GET("tags")
    suspend fun getTags(
        @Query("image_url") imageUrl: String,
        @Query("api_key") apiKey: String = ImaggaRetrofitInstance.getApiKey(),
        @Query("api_secret") apiSecret: String = ImaggaRetrofitInstance.getApiSecret()
    ): TagResponse
}

data class TagResponse(
    val result: TagResult,
    val status: Status
)

data class TagResult(
    val tags: List<Tag>
)

data class Tag(
    val confidence: Double,
    val tag: TagInfo
)

data class TagInfo(
    val en: String
)

data class Status(
    val type: String,
    val text: String
)

object ImaggaRetrofitInstance {
    private const val BASE_URL = "https://api.imagga.com/v2/"
    private const val API_KEY = "acc_e0da001a3c14c26"
    private const val API_SECRET = "b557400bbe118c7101d3797027787d7a"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ImaggaAPI = retrofit.create(ImaggaAPI::class.java)

    fun getApiKey(): String = API_KEY
    fun getApiSecret(): String = API_SECRET
}

class ImageDAO {
    private val apiService = ImaggaRetrofitInstance.apiService

    /**
     * Gets tags for an image with the given URL
     * @param imageURL URL of the image to tag
     * @return List of tags for the image
     * @throws InvalidImageURLException if the image URL is invalid
     */
    suspend fun getTags(imageURL: String): List<String> {
        // Validate the URL format
        try {
            URL(imageURL)
        } catch (e: MalformedURLException) {
            throw InvalidImageURLException("Invalid image URL format: $imageURL")
        }

        // Call the API to get image tags
        val response = apiService.getTags(imageURL)

        // Return the list of tags in English
        return response.result.tags.map { it.tag.en }
    }
}