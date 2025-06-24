package etf.ri.rma.newsfeedapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import etf.ri.rma.newsfeedapp.data.database.dao.NewsDao
import etf.ri.rma.newsfeedapp.data.database.dao.NewsTagDao
import etf.ri.rma.newsfeedapp.data.database.dao.TagDao
import etf.ri.rma.newsfeedapp.model.News
import etf.ri.rma.newsfeedapp.model.Tags
import etf.ri.rma.newsfeedapp.model.NewsTags
import kotlinx.coroutines.flow.first

@Database(
    entities = [News::class, Tags::class, NewsTags::class],
    version = 2,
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