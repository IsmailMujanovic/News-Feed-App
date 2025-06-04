package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.data.network.ImagaDAO
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import etf.ri.rma.newsfeedapp.model.NewsItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object NewsData {


    // Initial news data populated from the web service
    val initialNewsData = listOf(
        NewsItem(
            uuid = "ed1a8c50-4ffc-41e1-b0d0-db8f3d933f16",
            title = "Sam Altman's Worldcoin Plummets After Japan Probe Into Crypto Exchange",
            snippet = "Sam Altman's Worldcoin project, which scans people's irises in exchange for a digital ID and cryptocurrency, is facing a probe in Japan over whether a crypto exchange that lists its token is properly registered.",
            imageUrl = "https://assets.bwbx.io/images/users/iqjWHBFdfxIU/ilfMxkj57_cg/v1/1200x800.jpg",
            category = "Tehnologija",
            isFeatured = true,
            source = "Bloomberg",
            publishedDate = "21-06-2024",
            imageTags = ArrayList(listOf("business", "finance", "cryptocurrency", "technology"))
        ),
        NewsItem(
            uuid = "62aa1b4d-7a34-45e9-8c37-d42cb6c5b7ce",
            title = "DeSantis Takes the Lead in GOP Primary, But Trump Remains Strong",
            snippet = "Florida Governor Ron DeSantis has taken a narrow lead in the Republican primary race according to recent polls, though former President Donald Trump maintains strong support among the party base.",
            imageUrl = "https://example.com/desantis.jpg",
            category = "Politika",
            isFeatured = true,
            source = "Political Observer",
            publishedDate = "20-06-2024",
            imageTags = ArrayList(listOf("politics", "election", "republican", "campaign"))
        ),
        NewsItem(
            uuid = "f7b86c21-8e5d-4c38-9a1a-f7e42c0da788",
            title = "New AI Model Can Predict Protein Structures With Unprecedented Accuracy",
            snippet = "Researchers have developed a new artificial intelligence model that can predict protein structures with greater accuracy than previous methods, potentially revolutionizing drug discovery and development.",
            imageUrl = "https://example.com/protein-ai.jpg",
            category = "Nauka",
            isFeatured = false,
            source = "Science Today",
            publishedDate = "19-06-2024",
            imageTags = ArrayList(listOf("science", "research", "artificial intelligence", "biology"))
        ),
        NewsItem(
            uuid = "d5a1e8c2-3f9b-4b7a-8d0c-c9e6f3b5a842",
            title = "Manchester United Secures Major Sponsorship Deal",
            snippet = "Manchester United has announced a record-breaking sponsorship deal worth over £200 million, providing a significant boost to the club's finances ahead of the new season.",
            imageUrl = "https://example.com/manutd.jpg",
            category = "Sport",
            isFeatured = false,
            source = "Sports Network",
            publishedDate = "18-06-2024",
            imageTags = ArrayList(listOf("football", "soccer", "sports", "business"))
        ),
        NewsItem(
            uuid = "a3c2d6e8-4f5a-9b7c-1d2e-3f4a5b6c7d8e",
            title = "Climate Change Summit Reaches Landmark Agreement",
            snippet = "World leaders have reached a landmark agreement at the latest climate change summit, committing to more ambitious carbon reduction targets and increased funding for renewable energy projects.",
            imageUrl = "https://example.com/climate-summit.jpg",
            category = "Politika",
            isFeatured = false,
            source = "Global News",
            publishedDate = "17-06-2024",
            imageTags = ArrayList(listOf("climate", "environment", "politics", "global"))
        ),
        NewsItem(
            uuid = "b4e2d1c3-8f7a-6e5d-4c3b-2a1d9f8e7d6c",
            title = "Breakthrough in Quantum Computing Achieved",
            snippet = "Scientists have achieved a significant breakthrough in quantum computing, successfully demonstrating quantum supremacy in a practical application for the first time.",
            imageUrl = "https://example.com/quantum.jpg",
            category = "Tehnologija",
            isFeatured = true,
            source = "Tech Review",
            publishedDate = "16-06-2024",
            imageTags = ArrayList(listOf("quantum", "computing", "technology", "science"))
        ),
        NewsItem(
            uuid = "9c8b7a6d-5e4f-3c2d-1b0a-9f8e7d6c5b4a",
            title = "Record Breaking Performance at Swimming Championships",
            snippet = "Multiple world records were broken at the International Swimming Championships, with several athletes qualifying for the upcoming Olympic Games.",
            imageUrl = "https://example.com/swimming.jpg",
            category = "Sport",
            isFeatured = true,
            source = "Sports Chronicle",
            publishedDate = "15-06-2024",
            imageTags = ArrayList(listOf("swimming", "sports", "championship", "olympic"))
        ),
        NewsItem(
            uuid = "7f6e5d4c-3b2a-1f0e-9d8c-7b6a5d4c3b2a",
            title = "Economic Growth Exceeds Expectations in Q2",
            snippet = "The economy has grown at a faster rate than analysts predicted in the second quarter, with key sectors showing robust recovery despite global challenges.",
            imageUrl = "https://example.com/economy.jpg",
            category = "Ekonomija",
            isFeatured = false,
            source = "Financial Times",
            publishedDate = "14-06-2024",
            imageTags = ArrayList(listOf("economy", "finance", "business", "growth"))
        ),
        NewsItem(
            uuid = "5d4c3b2a-1f0e-9d8c-7b6a-5d4c3b2a1f0e",
            title = "Breakthrough Drug Shows Promise for Alzheimer's Treatment",
            snippet = "A new drug developed for Alzheimer's disease has shown promising results in clinical trials, potentially offering hope for millions of patients worldwide.",
            imageUrl = "https://example.com/alzheimers.jpg",
            category = "Nauka",
            isFeatured = true,
            source = "Medical Journal",
            publishedDate = "13-06-2024",
            imageTags = ArrayList(listOf("medicine", "health", "research", "alzheimers"))
        ),
        NewsItem(
            uuid = "3b2a1f0e-9d8c-7b6a-5d4c-3b2a1f0e9d8c",
            title = "Major Cybersecurity Breach Affects Millions",
            snippet = "A major cybersecurity breach has exposed the personal data of millions of users across multiple platforms, raising concerns about online security measures.",
            imageUrl = "https://example.com/cybersecurity.jpg",
            category = "Tehnologija",
            isFeatured = false,
            source = "Tech Security",
            publishedDate = "12-06-2024",
            imageTags = ArrayList(listOf("cybersecurity", "technology", "data", "privacy"))
        )
    )

    private val newsDAO = NewsDAO(initialNewsData)
    private val imageDAO = ImagaDAO()

    suspend fun getAllNews(): List<NewsItem> = withContext(Dispatchers.IO) {
        try {
            val apiNews = newsDAO.fetchAllStoriesFromApi()
            if (apiNews.isNotEmpty()) {
                return@withContext apiNews
            }
            // If no API news fetched yet, return initial data populated from web service
            return@withContext initialNewsData
        } catch (e: Exception) {
            // In case of error, return initial data
            return@withContext initialNewsData
        }
    }

    suspend fun getNewsForCategoryWithFeatured(category: String): List<NewsItem> =
        newsDAO.getNewsForCategoryWithFeatured(category)


    // Function to fetch tags for an image URL
    suspend fun getImageTags(imageUrl: String?): ArrayList<String> {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return ArrayList()
        }

        return try {
            ArrayList(imageDAO.getTags(imageUrl))
        } catch (e: Exception) {
            ArrayList()
        }
    }

    private val imageTagsCache = mutableMapOf<String, ArrayList<String>>() // imageUrl -> tags
    private val similarNewsCache = mutableMapOf<String, List<NewsItem>>() // uuid -> similar news

    suspend fun getImageTagsCached(imageUrl: String?): ArrayList<String> {
        if (imageUrl.isNullOrEmpty()) return ArrayList()
        imageTagsCache[imageUrl]?.let { return it }
        val tags = getImageTags(imageUrl)
        imageTagsCache[imageUrl] = tags
        return tags
    }

    suspend fun getSimilarStoriesCached(uuid: String): List<NewsItem> {
        similarNewsCache[uuid]?.let { return it }
        val stories = newsDAO.getSimilarStories(uuid)
        similarNewsCache[uuid] = stories
        return stories
    }
}