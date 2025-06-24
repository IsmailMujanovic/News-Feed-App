package etf.ri.rma.newsfeedapp.data

import etf.ri.rma.newsfeedapp.data.NewsDatabase
import etf.ri.rma.newsfeedapp.data.database.entities.NewsEntity
import etf.ri.rma.newsfeedapp.data.database.entities.NewsTagCrossRef
import etf.ri.rma.newsfeedapp.data.database.entities.TagEntity
import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.model.TagValue
import kotlinx.coroutines.flow.first
import java.util.ArrayList

class SavedNewsDAO(private val database: NewsDatabase) {
    /**
     * Saves a news item to the database
     * @param news News item to save
     * @return true if the news was saved, false if it already exists
     */
    suspend fun saveNews(news: NewsItem): Boolean {
        // Check if news with this UUID already exists
        val existingNews = database.newsDao().getNewsWithTagsByUuid(news.uuid)
        if (existingNews != null) {
            return false
        }

        // Convert to entity and insert
        val newsEntity = NewsEntity.fromNewsItem(news)
        val newsId = database.newsDao().insertNews(newsEntity)

        // Save tags if present
        if (news.imageTags.isNotEmpty()) {
            val tagStrings = news.imageTags.map { it.value }
            addTags(tagStrings, newsId.toInt())
        }

        return true
    }

    /**
     * Returns all news items from the database
     * @return List of all news items with their tags
     */
    suspend fun allNews(): List<NewsItem> {
        val newsWithTags = database.newsDao().getAllNewsWithTags().first()
        return newsWithTags.map { newsWithTag ->
            newsWithTag.toNewsItem()
        }
    }

    /**
     * Returns news items of a specific category
     * @param category Category to filter by
     * @return List of news items in the category
     */
    suspend fun getNewsWithCategory(category: String): List<NewsItem> {
        val newsWithTags = database.newsDao().getNewsByCategoryWithTags(category).first()
        return newsWithTags.map { it.toNewsItem() }
    }

    /**
     * Adds tags to a news item
     * @param tags List of tags to add
     * @param newsId ID of the news item
     * @return Number of new tags added to the database
     */
    suspend fun addTags(tags: List<String>, newsId: Int): Int {
        // Get existing tags to avoid duplicates
        val existingTags = database.tagDao().getAllTags()
        val existingTagValues = existingTags.map { it.value }

        // Separate new tags from existing ones
        val newTags = tags.filter { !existingTagValues.contains(it) }
        val existingTagsToUse = tags.filter { existingTagValues.contains(it) }

        // Insert new tags and get their IDs
        val newTagEntities = newTags.map { TagEntity(value = it) }
        val newTagIds = database.tagDao().insertTags(newTagEntities)

        // Get IDs of existing tags that we need
        val existingTagIds = existingTags
            .filter { existingTagsToUse.contains(it.value) }
            .map { it.id }

        // Create cross-references for all tags (new and existing)
        val crossRefs = (newTagIds + existingTagIds).map { tagId ->
            NewsTagCrossRef(newsId = newsId.toLong(), tagId = tagId)
        }

        // Insert the cross-references
        database.newsTagDao().insertNewsTagCrossRefs(crossRefs)

        // Return count of new tags added
        return newTags.size
    }

    /**
     * Gets tags for a news item
     * @param newsId ID of the news item
     * @return List of tag strings
     */
    suspend fun getTags(newsId: Int): List<String> {
        val newsWithTags = database.newsDao().getNewsWithTagsById(newsId.toLong())
        return newsWithTags?.tags?.map { it.value } ?: emptyList()
    }

    /**
     * Gets news items that have at least one of the provided tags
     * @param tags List of tags to match
     * @return List of news items with matching tags, sorted by date
     */
    suspend fun getSimilarNews(tags: List<String>): List<NewsItem> {
        val newsWithMatchingTags = database.newsDao().getNewsWithMatchingTags(tags)
        return newsWithMatchingTags.map { it.toNewsItem() }
    }
}

