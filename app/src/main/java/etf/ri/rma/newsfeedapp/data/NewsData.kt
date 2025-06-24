package etf.ri.rma.newsfeedapp.data

import android.content.Context
import etf.ri.rma.newsfeedapp.data.network.ImagaDAO
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.data.repository.NewsRepository
import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.model.TagValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

object NewsData {
    val newsDAO = NewsDAO()
    private val imagaDAO = ImagaDAO()
    private val initialNewsList = createInitialNewsList()
    private val allNewsCache = mutableListOf<NewsItem>().apply {
        addAll(initialNewsList)
    }
    private val imageTagsCache = mutableMapOf<String, List<String>>()
    private val similarStoriesCache = mutableMapOf<String, List<NewsItem>>()
    private lateinit var repository: NewsRepository
    private var isInitialized = false
    private lateinit var appContext: Context

    fun initialize(context: Context) {
        if (!isInitialized) {
            appContext = context.applicationContext
            val database = NewsDatabase.getDatabase(context)
            repository = NewsRepository(
                database, newsDAO, imagaDAO, context
            )
            isInitialized = true

            // Seed the database with initial news
            CoroutineScope(Dispatchers.IO).launch {
                val databaseNews = repository.getAllNews().first()
                if (databaseNews.isEmpty()) {
                    repository.saveAllNews(initialNewsList)
                }
            }
        }
    }

    suspend fun getAndSaveImageTags(newsItem: NewsItem): NewsItem {
        val tags = getImageTagsCached(newsItem.imageUrl)

        // Convert the String tags to TagValue objects
        val tagValues = tags.map { TagValue(value = it) }
        val updatedNews = newsItem.copy(imageTags = ArrayList(tagValues))

        repository.saveNews(updatedNews)

        // After finding tags from image, call addTags
        val newsEntity = repository.getNewsEntityByUuid(updatedNews.uuid)
        val newsId = newsEntity?.id?.toInt() ?: 0

        if (newsId > 0 && tags.isNotEmpty()) {
            repository.addTags(tags, newsId)
        }

        return updatedNews
    }

    // Create initial list of 10 news items from different categories
    private fun createInitialNewsList(): List<NewsItem> {
        return listOf(
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Otkriven novi planet sličan Zemlji",
                snippet = "Znanstvenici su otkrili novi planet u naseljivoj zoni svoje zvijezde koji pokazuje znakove tekuće vode i atmosfere slične Zemljinoj.",
                imageUrl = "https://example.com/planet-image.jpg",
                category = "Nauka",
                isFeatured = true,
                source = "science.com",
                publishedDate = "30-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Revolucionarni novi električni automobil predstavljen",
                snippet = "Vodeći proizvođač električnih vozila predstavio je revolucionarni novi model s dometom od preko 1000 kilometara s jednim punjenjem.",
                imageUrl = "https://example.com/car-image.jpg",
                category = "Tehnologija",
                isFeatured = false,
                source = "tech.com",
                publishedDate = "29-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Revolucija u umjetnoj inteligenciji",
                snippet = "Nova generacija AI sustava pokazuje nevjerojatne sposobnosti razumijevanja i generiranja ljudskog jezika.",
                imageUrl = "https://example.com/ai-image.jpg",
                category = "Tehnologija",
                isFeatured = true,
                source = "ai.com",
                publishedDate = "28-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Otkriven novi dinosaur u Južnoj Americi",
                snippet = "Paleontolozi su otkrili fosile prethodno nepoznate vrste dinosaura u Patagoniji, za koju se vjeruje da je bila jedan od najvećih mesoždera svog vremena.",
                imageUrl = "https://example.com/dino-image.jpg",
                category = "Nauka",
                isFeatured = false,
                source = "science.org",
                publishedDate = "27-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Novi svjetski rekord u maratonu",
                snippet = "Kenijski trkač oborio je svjetski rekord u maratonu za nevjerojatnih 30 sekundi na jučerašnjem natjecanju u Berlinu.",
                imageUrl = "https://example.com/marathon-image.jpg",
                category = "Sport",
                isFeatured = true,
                source = "sports.com",
                publishedDate = "26-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Znanstvenici razvili novu metodu recikliranja plastike",
                snippet = "Nova metoda omogućuje recikliranje prethodno nereciklabilnih vrsta plastike, potencijalno revolucionirajući industriju upravljanja otpadom.",
                imageUrl = "https://example.com/recycling-image.jpg",
                category = "Nauka",
                isFeatured = false,
                source = "science.net",
                publishedDate = "25-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Predsjednik najavio nove ekonomske reforme",
                snippet = "U jučerašnjem obraćanju naciji, predsjednik je najavio sveobuhvatne ekonomske reforme usmjerene na povećanje zaposlenosti i gospodarski rast.",
                imageUrl = "https://example.com/politics-image1.jpg",
                category = "Politika",
                isFeatured = false,
                source = "politik.hr",
                publishedDate = "24-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Novak Đoković osvojio 25. Grand Slam naslov",
                snippet = "Srpski tenisač Novak Đoković osvojio je svoj 25. Grand Slam naslov, postavivši novi rekord u povijesti tenisa.",
                imageUrl = "https://example.com/sport-image2.jpg",
                category = "Sport",
                isFeatured = false,
                source = "eurosport.com",
                publishedDate = "23-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Popularna glumica dobila glavnu ulogu u novom blockbusteru",
                snippet = "Hollywood je u iščekivanju nakon što je potvrđeno da će popularna glumica preuzeti glavnu ulogu u nadolazećem blockbusteru.",
                imageUrl = "https://example.com/entertainment-image1.jpg",
                category = "Magazin",
                isFeatured = true,
                source = "hollywood.com",
                publishedDate = "22-05-2025"
            )
        )
    }

    // Get all news items (initial + fetched)
    suspend fun getAllNews(): List<NewsItem> {
        return try {
            val news = repository.fetchAllNews()
            // After fetching news from web service, save them
            repository.saveAllNews(news)
            news
        } catch (e: Exception) {
            // Return empty list if there's an error
            emptyList()
        }
    }

    // Add news to cache
    private fun addNewsToCache(news: List<NewsItem>) {
        allNewsCache.addAll(news)
    }

    // Get top news by category with caching logic
    suspend fun getTopNewsByCategory(category: String): List<NewsItem> {
        return try {
            val news = repository.fetchNewsByCategory(category)
            // After fetching news from web service, save them
            repository.saveAllNews(news)
            news
        } catch (e: Exception) {
            // Return empty list if there's an error
            emptyList()
        }
    }

    // Get image tags with caching
    suspend fun getImageTagsCached(imageUrl: String?): List<String> {
        if (imageUrl.isNullOrEmpty()) return emptyList()

        // Check if we already have the tags in the cache
        if (imageTagsCache.containsKey(imageUrl)) {
            return imageTagsCache[imageUrl] ?: emptyList()
        }

        // Check if we have this news item in the database with tags
        val existingNews = repository.getNewsByImageUrl(imageUrl)
        if (existingNews != null && existingNews.imageTags.isNotEmpty()) {
            // Convert ArrayList<TagValue> to List<String>
            val tagStrings = existingNews.imageTags.map { it.value }
            imageTagsCache[imageUrl] = tagStrings
            return tagStrings
        }

        // If not in cache or database, fetch from network
        return try {
            val tags = imagaDAO.getTags(imageUrl)
            imageTagsCache[imageUrl] = tags

            // Find the news with this image URL and add the tags
            val newsWithImage = repository.getNewsByImageUrl(imageUrl)
            if (newsWithImage != null) {
                val newsId = (newsWithImage as? NewsItem)?.uuid?.toInt() ?: 0
                if (newsId > 0) {
                    repository.addTags(tags, newsId)
                }
            }

            tags
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Get similar stories with caching
    suspend fun getSimilarStoriesCached(uuid: String): List<NewsItem> {
        // Check cache first
        similarStoriesCache[uuid]?.let { return it }

        return try {
            val news = repository.getNewsByUuid(uuid)
            if (news != null) {
                // Convert ArrayList<TagValue> to List<String>
                val tagStrings = news.imageTags.map { it.value }
                val similarNews = repository.getSimilarNews(uuid, tagStrings)
                similarStoriesCache[uuid] = similarNews
                similarNews
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Helper functions
    private fun mapCategoryToApiCategory(category: String): String {
        return when (category.lowercase()) {
            "nauka" -> "science"
            "tehnologija" -> "tech"
            "politika" -> "politics"
            "sport" -> "sports"
            else -> category.lowercase()
        }
    }

    private fun mapApiCategoryToAppCategory(apiCategory: String): String {
        return when (apiCategory.lowercase()) {
            "tech" -> "Tehnologija"
            "science" -> "Nauka"
            "politics" -> "Politika"
            "sports" -> "Sport"
            else -> apiCategory.replaceFirstChar { it.uppercase() }
        }
    }

    private fun combineNewsWithFeatured(existingNews: List<NewsItem>, featuredNews: List<NewsItem>): List<NewsItem> {
        // Create a mutable copy of existing news with isFeatured set to false
        val standardNews = existingNews.map { it.copy(isFeatured = false) }

        // Create a list for featured news
        val featuredNewsUpdated = featuredNews.map { it.copy(isFeatured = true) }

        // Return featured at top, then standard (with duplicates removed)
        return (featuredNewsUpdated.distinctBy { it.uuid } + standardNews)
            .distinctBy { it.uuid }
    }
}