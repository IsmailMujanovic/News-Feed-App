package etf.ri.rma.newsfeedapp.data.network

import etf.ri.rma.newsfeedapp.data.NewsApiItem
import etf.ri.rma.newsfeedapp.data.NewsData
import etf.ri.rma.newsfeedapp.data.NewsResponse
import etf.ri.rma.newsfeedapp.data.NewsRetrofitInstance
import etf.ri.rma.newsfeedapp.data.network.api.NewsApiService
import etf.ri.rma.newsfeedapp.data.network.exception.InvalidUUIDException
import etf.ri.rma.newsfeedapp.model.NewsItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class NewsDAO(initialData: List<NewsItem> = emptyList()) {
    private var apiService = NewsRetrofitInstance.apiService
    private val apiKey = NewsRetrofitInstance.getApiKey()

    // Cache for all news fetched during current app session
    private val allNewsCache = ArrayList<NewsItem>(initialData)

    // Cache for news by category
    private val categoryNewsCache = mutableMapOf<String, List<NewsItem>>()

    // Track when each category was last fetched
    private val lastFetchTime = mutableMapOf<String, Long>()

    /**
     * Returns news for the specified category with featured items at the top
     * @param category Category to get news for
     * @return List of news items with featured items at the top
     */
    suspend fun getNewsForCategoryWithFeatured(category: String): List<NewsItem> {
        val now = Instant.now().toEpochMilli()

        // Map to API category format
        val apiCategory = mapCategoryToApiCategory(category)
        val lastFetch = lastFetchTime[apiCategory] ?: 0L

        // Get cached news for this category
        val cachedNews = allNewsCache.filter { mapCategoryToApiCategory(it.category) == apiCategory }

        return if (now - lastFetch < 30_000) {
            // Less than 30s: return all cached news for this category
            cachedNews
        } else {
            // More than 30s: fetch 3 new, add to top as featured
            val apiNews = apiService.getTopStoriesByCategory(
                category = apiCategory,
                apiToken = apiKey,
                limit = 3
            ).data.map { it.toNewsItem() }

            // Remove duplicates (by uuid)
            val newNews = apiNews.filter { apiItem -> cachedNews.none { it.uuid == apiItem.uuid } }
            allNewsCache.addAll(newNews)
            lastFetchTime[apiCategory] = now

            // Prepare the list: 3 featured (from API, or from cache if duplicate), then rest as standard
            val featuredUuids = apiNews.map { it.uuid }
            val featuredNews = cachedNews.filter { featuredUuids.contains(it.uuid) }
                .map { it.copy(isFeatured = true) } +
                    newNews.map { it.copy(isFeatured = true) }

            // Remove featured from cachedNews to avoid duplicates
            val standardNews = cachedNews.filter { !featuredUuids.contains(it.uuid) }
                .map { it.copy(isFeatured = false) }

            // Featured at top, then standard
            (featuredNews.distinctBy { it.uuid } + standardNews)
        }
    }

    /**
     * Gets top stories from the specified category
     * @param category One of: general, science, sports, business, health, entertainment, tech, politics, food, travel
     * @return List of 3 news items from the category
     */
    suspend fun getTopStoriesByCategory(category: String): List<NewsItem> {
        // Map the app category to API category if needed
        val apiCategory = mapCategoryToApiCategory(category)

        val now = Instant.now().toEpochMilli()
        val lastFetch = lastFetchTime[apiCategory] ?: 0L

        if (now - lastFetch < 30_000 && categoryNewsCache.containsKey(apiCategory)) {
            return categoryNewsCache[apiCategory] ?: emptyList()
        }

        // Get response from API
        val response = apiService.getTopStoriesByCategory(
            category = apiCategory,
            apiToken = apiKey,
            limit = 3  // Limit to 3 news items
        )

        // Convert response to NewsItem objects
        val newsItems = response.data.map { it.toNewsItem() }

        // Cache the results
        categoryNewsCache[apiCategory] = newsItems
        lastFetchTime[apiCategory] = now
        allNewsCache.addAll(newsItems)

        return newsItems
    }

    /**
     * Returns all stories retrieved during the current app session
     * @return List of all cached news items
     */
    fun getAllStories(): List<NewsItem> {
        return allNewsCache.distinctBy { it.uuid }
    }

    /**
     * Gets similar stories to the one with the given UUID
     * @param uuid UUID of the news item
     * @return List of 2 similar news items from the same category
     * @throws InvalidUUIDException if the UUID format is invalid
     */
    suspend fun getSimilarStories(uuid: String): List<NewsItem> {
        // Validate UUID format
        try {
            UUID.fromString(uuid)
        } catch (e: IllegalArgumentException) {
            throw InvalidUUIDException("Invalid UUID format: $uuid")
        }

        // Find the news item with the given UUID in the cache
        val newsItem = allNewsCache.find { it.uuid == uuid }

        if (newsItem != null) {
            // If found in cache, get other items from the same category
            val sameCategory = allNewsCache.filter {
                it.category == newsItem.category && it.uuid != uuid
            }.take(2)

            if (sameCategory.size == 2) {
                return sameCategory
            }
        }

        // If not found in cache or not enough similar items, call the API
        val response = apiService.getSimilarStories(
            uuid = uuid,
            apiToken = apiKey,
            limit = 2
        )

        val similarItems = response.data
            .map { it.toNewsItem() }
            .filter { it.uuid != uuid } // Filter out the original item
            .distinctBy { it.uuid }     // Ensure no duplicates by UUID
            .take(2)                    // Take only 2 items

        // Cache the results
        allNewsCache.addAll(similarItems)

        return similarItems
    }

    // Helper function to map app categories to API categories
    private fun mapCategoryToApiCategory(category: String): String {
        return when (category.lowercase()) {
            "nauka" -> "science"
            "tehnologija" -> "tech"
            "politika" -> "politics"
            "sport" -> "sports"
            else -> category.lowercase()
        }
    }

    // Helper extension function to convert API model to app model
    private fun NewsApiItem.toNewsItem(): NewsItem {
        // Convert the API date format to the app's date format
        val apiDateFormat = DateTimeFormatter.ISO_DATE_TIME
        val appDateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        val date = try {
            LocalDateTime.parse(this.publishedAt, apiDateFormat)
                .format(appDateFormat)
        } catch (e: Exception) {
            this.publishedAt // Fallback to original string if parsing fails
        }

        return NewsItem(
            uuid = this.uuid,
            title = this.title,
            snippet = this.snippet,
            imageUrl = this.imageUrl,
            category = mapApiCategoryToAppCategory(this.categories.firstOrNull() ?: "Uncategorized"),
            isFeatured = this.relevanceScore?.let { it > 0.8 } ?: false,
            source = this.source,
            publishedDate = date,
            imageTags = ArrayList()
        )
    }

    // Map API categories to app categories
    private fun mapApiCategoryToAppCategory(apiCategory: String): String {
        return when (apiCategory.lowercase()) {
            "tech" -> "Tehnologija"
            "science" -> "Nauka"
            "politics" -> "Politika"
            "sports" -> "Sport"
            else -> apiCategory.replaceFirstChar { it.uppercase() }
        }
    }

    suspend fun fetchAllStoriesFromApi(): List<NewsItem> {
        val response = apiService.getAllStories(apiToken = apiKey)
        val newsItems = response.data.map { it.toNewsItem() }
        allNewsCache.addAll(newsItems)
        return newsItems
    }

    fun setApiService(service: NewsApiService) {
        this.apiService = service
    }


    suspend fun getSimilarWithSource(uuidnews: String, source: String): String? {
        try {
            UUID.fromString(uuidnews)
        } catch (e: IllegalArgumentException) {
            throw InvalidUUIDException("Invalid UUID format: $uuidnews")
        }

        val response = apiService.getSimilarStories(
            uuid = uuidnews,
            apiToken = apiKey,
            limit = 5
        )

        val similar = response.data.firstOrNull { it.source.equals(source, ignoreCase = true) }
        return similar?.url
    }
}