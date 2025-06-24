package etf.ri.rma.newsfeedapp.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import etf.ri.rma.newsfeedapp.data.database.entities.NewsEntity
import etf.ri.rma.newsfeedapp.data.database.entities.NewsTagCrossRef
import etf.ri.rma.newsfeedapp.data.database.entities.TagEntity
import etf.ri.rma.newsfeedapp.data.database.relations.NewsWithTags
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Transaction
    @Query("SELECT * FROM news ORDER BY publishedDate DESC")
    fun getAllNewsWithTags(): Flow<List<NewsWithTags>>

    @Transaction
    @Query("SELECT * FROM news WHERE category = :category ORDER BY publishedDate DESC")
    fun getNewsByCategoryWithTags(category: String): Flow<List<NewsWithTags>>

    @Transaction
    @Query("SELECT * FROM news WHERE uuid = :uuid")
    suspend fun getNewsWithTagsByUuid(uuid: String): NewsWithTags?

    @Query("SELECT * FROM news WHERE imageUrl = :imageUrl")
    suspend fun getNewsEntityByImageUrl(imageUrl: String): NewsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: NewsEntity): Long

    @Query("DELETE FROM news WHERE uuid = :uuid")
    suspend fun deleteNewsByUuid(uuid: String)

    @Transaction
    @Query("SELECT * FROM news WHERE id = :newsId")
    suspend fun getNewsWithTagsById(newsId: Long): NewsWithTags?

    @Transaction
    @Query("SELECT DISTINCT n.* FROM news n " +
            "JOIN NewsTags nt ON n.id = nt.newsId " +
            "JOIN Tags t ON nt.tagId = t.id " +
            "WHERE t.value IN (:tags) " +
            "ORDER BY n.publishedDate DESC")
    suspend fun getNewsWithMatchingTags(tags: List<String>): List<NewsWithTags>

    // Add this query to NewsDao interface
    @Query("SELECT * FROM news WHERE uuid = :uuid")
    suspend fun getNewsEntityByUuid(uuid: String): NewsEntity?
}

@Dao
interface TagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTags(tags: List<TagEntity>): List<Long>

    @Query("SELECT * FROM Tags")
    suspend fun getAllTags(): List<TagEntity>

    @Query("SELECT * FROM Tags WHERE value LIKE :searchQuery")
    suspend fun searchTags(searchQuery: String): List<TagEntity>
}

@Dao
interface NewsTagDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsTagCrossRefs(crossRefs: List<NewsTagCrossRef>)

    @Query("DELETE FROM NewsTags WHERE newsId = :newsId")
    suspend fun deleteNewsTagsByNewsId(newsId: Long)
}