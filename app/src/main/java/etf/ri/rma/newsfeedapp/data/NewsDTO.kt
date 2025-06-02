package etf.ri.rma.newsfeedapp.data

import com.google.gson.annotations.SerializedName
import etf.ri.rma.newsfeedapp.model.NewsItem

data class NewsResponse(
    @SerializedName("data") val data: List<NewsApiItem>,
    @SerializedName("meta") val meta: MetaData
)

data class MetaData(
    @SerializedName("found") val found: Int,
    @SerializedName("returned") val returned: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("page") val page: Int
)

data class NewsApiItem(
    @SerializedName("uuid") val uuid: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("keywords") val keywords: String?,
    @SerializedName("snippet") val snippet: String,
    @SerializedName("url") val url: String,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("language") val language: String,
    @SerializedName("published_at") val publishedAt: String,
    @SerializedName("source") val source: String,
    @SerializedName("categories") val categories: List<String>,
    @SerializedName("relevance_score") val relevanceScore: Double?
)