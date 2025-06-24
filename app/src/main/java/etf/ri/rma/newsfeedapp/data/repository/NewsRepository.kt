package etf.ri.rma.newsfeedapp.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import etf.ri.rma.newsfeedapp.data.NewsDatabase
import etf.ri.rma.newsfeedapp.data.database.entities.NewsEntity
import etf.ri.rma.newsfeedapp.data.network.ImagaDAO
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.model.NewsItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import etf.ri.rma.newsfeedapp.model.TagValue

class NewsRepository(
    private val database: NewsDatabase,
    private val newsDAO: NewsDAO,
    private val imagaDAO: ImagaDAO,
    private val context: Context
) {
    private val savedNewsDAO = database.savedNewsDAO()

    // Check if device is connected to the internet
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            else -> false
        }
    }

    // Get all news with their tags
    fun getAllNews(): Flow<List<NewsItem>> {
        return database.newsDao().getAllNewsWithTags().map { newsWithTagsList ->
            newsWithTagsList.map { it.toNewsItem() }
        }
    }

    // Get news by category with their tags
    fun getNewsByCategory(category: String): Flow<List<NewsItem>> {
        return database.newsDao().getNewsByCategoryWithTags(category).map { newsWithTagsList ->
            newsWithTagsList.map { it.toNewsItem() }
        }
    }

    // Get a specific news item by UUID with its tags
    suspend fun getNewsByUuid(uuid: String): NewsItem? {
        return database.newsDao().getNewsWithTagsByUuid(uuid)?.toNewsItem()
    }

    // Get a news item by image URL
    suspend fun getNewsByImageUrl(imageUrl: String?): NewsItem? {
        if (imageUrl == null) return null
        return database.newsDao().getNewsEntityByImageUrl(imageUrl)?.toNewsItem()
    }

    suspend fun getNewsEntityByUuid(uuid: String): NewsEntity? {
        return withContext(Dispatchers.IO) {
            database.newsDao().getNewsEntityByUuid(uuid)
        }
    }

    suspend fun saveNews(newsItem: NewsItem, tags: List<String> = emptyList()) {
        // Convert TagValue objects to strings if available
        val tagStrings = newsItem.imageTags.map { it.value }

        // Use the provided tags or the tags from the news item
        val tagsToUse = if (tags.isNotEmpty()) tags else tagStrings

        // Save the news entity
        val newsEntity = NewsEntity.fromNewsItem(newsItem)
        val newsId = database.newsDao().insertNews(newsEntity)

        // Add tags if available
        if (tagsToUse.isNotEmpty()) {
            addTags(tagsToUse, newsId.toInt())
        }
    }

    // Save multiple news items to the database
    suspend fun saveAllNews(newsItems: List<NewsItem>) {
        withContext(Dispatchers.IO) {
            newsItems.forEach { news ->
                savedNewsDAO.saveNews(news)
            }
        }
    }

    // Delete a news item by UUID
    suspend fun deleteNewsByUuid(uuid: String) {
        withContext(Dispatchers.IO) {
            database.newsDao().deleteNewsByUuid(uuid)
        }
    }

    // Add tags to a news item
    suspend fun addTags(tags: List<String>, newsId: Int): Int {
        return savedNewsDAO.addTags(tags, newsId)
    }

    // Get tags for a news item
    suspend fun getTags(newsId: Int): List<String> {
        return savedNewsDAO.getTags(newsId)
    }

    // Get similar news based on tags
    suspend fun getSimilarNews(uuid: String, tags: List<String>): List<NewsItem> {
        return if (isNetworkAvailable()) {
            // Get from network
            try {
                val networkSimilar = newsDAO.getSimilarStories(uuid)
                // Save to database
                saveAllNews(networkSimilar)
                networkSimilar.take(2)
            } catch (e: Exception) {
                // Fallback to database if network call fails
                savedNewsDAO.getSimilarNews(tags).take(2)
            }
        } else {
            // Get from database when offline
            savedNewsDAO.getSimilarNews(tags).take(2)
        }
    }

    // Get image tags for a news item
    suspend fun getImageTags(newsItem: NewsItem): List<String> {
        // Check if we already have tags in the database
        val existingNews = getNewsByUuid(newsItem.uuid)
        if (existingNews != null && existingNews.imageTags.isNotEmpty()) {
            return existingNews.imageTags.map { it.value }
        }

        // If not in database and we have network, fetch from API
        return if (isNetworkAvailable() && !newsItem.imageUrl.isNullOrEmpty()) {
            try {
                val tags = imagaDAO.getTags(newsItem.imageUrl)
                // Create tag value objects from strings
                val tagValues = tags.map { TagValue(value = it) }
                // Save news with tags
                val updatedNews = newsItem.copy(imageTags = ArrayList(tagValues))
                saveNews(updatedNews, tags)
                tags
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }

    // Get all news items (online or offline)
    suspend fun fetchAllNews(): List<NewsItem> {
        return if (isNetworkAvailable()) {
            try {
                // Get from network
                val networkNews = newsDAO.fetchAllStoriesFromApi()
                // Save to database
                saveAllNews(networkNews)
                networkNews
            } catch (e: Exception) {
                // Fallback to database
                savedNewsDAO.allNews()
            }
        } else {
            // Get from database when offline
            savedNewsDAO.allNews()
        }
    }

    // Get top news by category (online or offline)
    suspend fun fetchNewsByCategory(category: String): List<NewsItem> {
        return if (isNetworkAvailable()) {
            try {
                // Get from network
                val networkNews = newsDAO.getTopStoriesByCategory(category)
                // Save to database
                saveAllNews(networkNews)
                networkNews
            } catch (e: Exception) {
                // Fallback to database
                savedNewsDAO.getNewsWithCategory(category)
            }
        } else {
            // Get from database when offline
            savedNewsDAO.getNewsWithCategory(category)
        }
    }
}