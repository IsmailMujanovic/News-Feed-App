package etf.ri.rma.newsfeedapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import etf.ri.rma.newsfeedapp.data.database.dao.NewsDao
import etf.ri.rma.newsfeedapp.data.database.dao.NewsTagDao
import etf.ri.rma.newsfeedapp.data.database.dao.TagDao
import etf.ri.rma.newsfeedapp.data.database.entities.NewsEntity
import etf.ri.rma.newsfeedapp.data.database.entities.NewsTagCrossRef
import etf.ri.rma.newsfeedapp.data.database.entities.TagEntity
import etf.ri.rma.newsfeedapp.model.NewsItem
import kotlinx.coroutines.flow.first

@Database(
    entities = [NewsEntity::class, TagEntity::class, NewsTagCrossRef::class],
    version = 1,
    exportSchema = false
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao
    abstract fun tagDao(): TagDao
    abstract fun newsTagDao(): NewsTagDao

    companion object {
        @Volatile
        private var INSTANCE: NewsDatabase? = null

        fun getDatabase(context: Context): NewsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NewsDatabase::class.java,
                    "news_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }

    fun savedNewsDAO(): SavedNewsDAO {
        return SavedNewsDAO(this)
    }
}