package etf.ri.rma.newsfeedapp.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TheNewsAPI {
    @GET("news/top")
    suspend fun getTopStoriesByCategory(
        @Query("category") category: String,
        @Query("api_token") apiToken: String,
        @Query("language") language: String = "en",
        @Query("limit") limit: Int = 10
    ): NewsResponse

    @GET("news/all")
    suspend fun getAllStories(
        @Query("api_token") apiToken: String,
        @Query("language") language: String = "en",
        @Query("limit") limit: Int = 20
    ): NewsResponse

    @GET("news/similar/{uuid}")
    suspend fun getSimilarStories(
        @Path("uuid") uuid: String,
        @Query("api_token") apiToken: String,
        @Query("limit") limit: Int = 5
    ): NewsResponse
}