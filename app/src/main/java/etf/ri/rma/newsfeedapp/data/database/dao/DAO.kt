package etf.ri.rma.newsfeedapp.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import etf.ri.rma.newsfeedapp.data.database.relations.NewsWithTags
import etf.ri.rma.newsfeedapp.model.News
import etf.ri.rma.newsfeedapp.model.NewsTags
import etf.ri.rma.newsfeedapp.model.Tags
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
    suspend fun getNewsEntityByImageUrl(imageUrl: String): News?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: News): Long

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
    suspend fun getNewsEntityByUuid(uuid: String): News?
}

@Dao
interface TagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTags(tags: List<Tags>): List<Long>

    @Query("SELECT * FROM Tags")
    suspend fun getAllTags(): List<Tags>

    @Query("SELECT * FROM Tags WHERE value LIKE :searchQuery")
    suspend fun searchTags(searchQuery: String): List<Tags>
}

@Dao
interface NewsTagDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsTagCrossRefs(crossRefs: List<NewsTags>)

    @Query("DELETE FROM NewsTags WHERE newsId = :newsId")
    suspend fun deleteNewsTagsByNewsId(newsId: Long)
}