package etf.ri.rma.newsfeedapp.model

import androidx.room.Entity

@Entity(
    tableName = "NewsTags",
    primaryKeys = ["newsId", "tagId"]
)
data class NewsTags(
    val newsId: Long,
    val tagId: Long
)