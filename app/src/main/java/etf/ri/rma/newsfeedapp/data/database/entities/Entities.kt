package etf.ri.rma.newsfeedapp.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.model.TagValue

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String,
    val title: String,
    val snippet: String,
    val imageUrl: String?,
    val category: String,
    val isFeatured: Boolean,
    val source: String,
    val publishedDate: String
) {
    companion object {
        fun fromNewsItem(newsItem: NewsItem): NewsEntity {
            return NewsEntity(
                uuid = newsItem.uuid,
                title = newsItem.title,
                snippet = newsItem.snippet,
                imageUrl = newsItem.imageUrl,
                category = newsItem.category,
                isFeatured = newsItem.isFeatured,
                source = newsItem.source,
                publishedDate = newsItem.publishedDate
            )
        }
    }

    fun toNewsItem(tags: List<String> = emptyList()): NewsItem {
        return NewsItem(
            uuid = uuid,
            title = title,
            snippet = snippet,
            imageUrl = imageUrl,
            category = category,
            isFeatured = isFeatured,
            source = source,
            publishedDate = publishedDate,
            imageTags = ArrayList(tags.map { TagValue(value = it) })
        )
    }
}

@Entity(tableName = "Tags")
data class TagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val value: String
)

@Entity(
    tableName = "NewsTags",
    primaryKeys = ["newsId", "tagId"]
)
data class NewsTagCrossRef(
    val newsId: Long,
    val tagId: Long
)