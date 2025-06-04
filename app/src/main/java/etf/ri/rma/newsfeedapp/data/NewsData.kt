package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.model.NewsItem
import kotlinx.coroutines.runBlocking
import java.util.UUID

object NewsData {
    private val newsDAO = NewsDAO()
    private val initialNewsList = createInitialNewsList()
    private val allNewsCache = mutableListOf<NewsItem>().apply {
        addAll(initialNewsList)
    }
    private val imageTagsCache = mutableMapOf<String, List<String>>()
    private val similarStoriesCache = mutableMapOf<String, List<NewsItem>>()
    private var isInitialized = false

    // Create initial list of 10 news items from different categories
    private fun createInitialNewsList(): List<NewsItem> {
        return listOf(
            NewsItem(
                uuid = "bec5c4b3-7a0d-431d-acd5-5bc30fd3fa3e",
                title = "Elon Musk criticism of Trump tax bill frustrates some Republicans",
                snippet = "Elon Musk criticized House Republicans' bill for increasing the budget deficit, while GOP lawmakers argue it benefits middle-class families with tax relief.",
                imageUrl = "https://static.foxnews.com/foxnews.com/content/uploads/2025/02/elon-musk-3.png",
                category = "Politika",
                isFeatured = true,
                source = "foxnews.com",
                publishedDate = "29-05-2025"
            ),
            NewsItem(
                uuid = "67bed2c1-716c-430e-8e9e-56e4d8804058",
                title = "Italian Princess Crashes Headfirst Into a Wall While on Motorcycle",
                snippet = "Princess Maria Carolina is recovering after a harrowing accident. The Italian royal shared on social media that she had been involved in a scary motorcycle accident.",
                imageUrl = "https://akns-images.eonline.com/eol_images/Entire_Site/20250529/538a9b13-556c-49dc-abcb-fbec3fda2687_1748527585.jpg",
                category = "Magazin",
                isFeatured = false,
                source = "eonline.com",
                publishedDate = "29-05-2025"
            ),
            NewsItem(
                uuid = "236bea50-1dea-4ba7-a481-790af87c3584",
                title = "Blink's budget buzzer gets some worthwhile upgrades",
                snippet = "Amazon's budget security camera company, Blink, has launched the second generation of its popular video doorbell with head-to-toe view and person detection.",
                imageUrl = "https://platform.theverge.com/wp-content/uploads/sites/2/2025/05/Blink-Video-Doorbell-1.jpg",
                category = "Tehnologija",
                isFeatured = true,
                source = "theverge.com",
                publishedDate = "29-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Znanstvenici otkrili novu vrstu u Jadranskom moru",
                snippet = "Tim istraživača otkrio je novu vrstu morskog beskralježnjaka koji bi mogao imati značajan utjecaj na lokalni ekosustav.",
                imageUrl = "https://example.com/science-image1.jpg",
                category = "Nauka",
                isFeatured = false,
                source = "znanost.hr",
                publishedDate = "28-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Hajduk osigurao naslov prvaka Hrvatske",
                snippet = "Nakon dramatične utakmice, Hajduk je osigurao naslov prvaka Hrvatske prvi put nakon više od 15 godina.",
                imageUrl = "https://example.com/sport-image1.jpg",
                category = "Sport",
                isFeatured = true,
                source = "sport.hr",
                publishedDate = "27-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Apple najavio revolucionarni AR uređaj",
                snippet = "Nakon godina spekulacija, Apple je konačno predstavio svoj novi AR uređaj koji obećava promijeniti način na koji koristimo tehnologiju.",
                imageUrl = "https://example.com/tech-image1.jpg",
                category = "Tehnologija",
                isFeatured = false,
                source = "techradar.com",
                publishedDate = "26-05-2025"
            ),
            NewsItem(
                uuid = UUID.randomUUID().toString(),
                title = "Nova studija pokazuje napredak u liječenju Alzheimerove bolesti",
                snippet = "Znanstvenici su postigli značajan napredak u razvoju novog lijeka koji pokazuje obećavajuće rezultate u usporavanju progresije Alzheimerove bolesti.",
                imageUrl = "https://example.com/science-image2.jpg",
                category = "Nauka",
                isFeatured = true,
                source = "science.org",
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
    fun getAllNews(): List<NewsItem> {
        return allNewsCache.distinctBy { it.uuid }
    }

    // Add news to cache
    fun addNewsToCache(news: List<NewsItem>) {
        allNewsCache.addAll(news)
    }

    // Get top news by category with caching logic
    suspend fun getTopNewsByCategory(category: String): List<NewsItem> {
        val apiCategory = mapCategoryToApiCategory(category)

        // Get existing news from this category
        val existingNews = allNewsCache.filter {
            mapApiCategoryToAppCategory(it.category.lowercase()) == category
        }

        // Get 3 featured news from category (either from API or cached)
        val featuredNews = try {
            val newItems = newsDAO.getTopStoriesByCategory(apiCategory)
            addNewsToCache(newItems) // Add to our global cache
            newItems
        } catch (e: Exception) {
            emptyList()
        }

        // Ensure featured news are at the top, no duplicates, and existing items that
        // match featured are marked as featured
        val result = combineNewsWithFeatured(existingNews, featuredNews)

        return result
    }

    // Get image tags with caching
    suspend fun getImageTagsCached(imageUrl: String?): List<String> {
        if (imageUrl == null) return emptyList()

        // Return cached tags if available
        imageTagsCache[imageUrl]?.let { return it }

        // Otherwise try to fetch tags
        return try {
            // Imagine we have an ImagaDAO to fetch tags
            // val tags = imagaDAO.getTags(imageUrl)
            // For now, return dummy tags
            val tags = listOf("news", "current events", "media")
            imageTagsCache[imageUrl] = tags
            tags
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Get similar stories with caching
    suspend fun getSimilarStoriesCached(uuid: String): List<NewsItem> {
        // Return cached similar stories if available
        similarStoriesCache[uuid]?.let { return it }

        // Otherwise try to fetch similar stories
        return try {
            val similar = newsDAO.getSimilarStories(uuid)
            similarStoriesCache[uuid] = similar
            addNewsToCache(similar) // Add to our global cache
            similar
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
            "magazin" -> "entertainment"
            else -> category.lowercase()
        }
    }

    private fun mapApiCategoryToAppCategory(apiCategory: String): String {
        return when (apiCategory.lowercase()) {
            "tech" -> "Tehnologija"
            "science" -> "Nauka"
            "politics" -> "Politika"
            "sports" -> "Sport"
            "entertainment" -> "Magazin"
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