package etf.ri.rma.newsfeedapp.data.database.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import etf.ri.rma.newsfeedapp.data.database.entities.NewsEntity
import etf.ri.rma.newsfeedapp.data.database.entities.NewsTagCrossRef
import etf.ri.rma.newsfeedapp.data.database.entities.TagEntity
import etf.ri.rma.newsfeedapp.model.NewsItem

data class NewsWithTags(
    @Embedded val news: NewsEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NewsTagCrossRef::class,
            parentColumn = "newsId",
            entityColumn = "tagId"
        )
    )
    val tags: List<TagEntity>
) {
    fun toNewsItem(): NewsItem {
        return news.toNewsItem(tags.map { it.value })
    }
}

data class TagWithNews(
    @Embedded val tag: TagEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NewsTagCrossRef::class,
            parentColumn = "tagId",
            entityColumn = "newsId"
        )
    )
    val news: List<NewsEntity>
)