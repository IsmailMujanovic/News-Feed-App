package etf.ri.rma.newsfeedapp.data.database.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import etf.ri.rma.newsfeedapp.model.News
import etf.ri.rma.newsfeedapp.model.NewsItem
import etf.ri.rma.newsfeedapp.model.NewsTags
import etf.ri.rma.newsfeedapp.model.Tags

data class NewsWithTags(
    @Embedded val news: News,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NewsTags::class,
            parentColumn = "newsId",
            entityColumn = "tagId"
        )
    )
    val tags: List<Tags>
) {
    fun toNewsItem(): NewsItem {
        return news.toNewsItem(tags.map { it.value })
    }
}

data class TagWithNews(
    @Embedded val tag: Tags,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NewsTags::class,
            parentColumn = "tagId",
            entityColumn = "newsId"
        )
    )
    val news: List<News>
)