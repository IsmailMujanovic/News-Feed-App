package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import etf.ri.rma.newsfeedapp.data.NewsData.getAllNews
import etf.ri.rma.newsfeedapp.model.NewsItem
import java.time.LocalDate
import java.util.Date

@Composable
fun NewsFeedScreen() {
    var newsItems: List<NewsItem> = getAllNews()
    var currentFilter by remember { mutableStateOf("Sve") }
    var currentDateFilter by remember { mutableStateOf("Nista") }
    val listState = rememberLazyListState()

    NewsList(newsItems = newsItems,
        listState = listState,
        currentFilter = currentFilter,
        currentDateFilter = currentDateFilter,
        onCategoryChange = { newCategory -> currentFilter = newCategory },
        onDateChange = { newDate -> currentDateFilter = newDate },
    )
}