package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import etf.ri.rma.newsfeedapp.data.NewsData.getAllNews
import etf.ri.rma.newsfeedapp.model.NewsItem
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun NewsList(
    navController: NavController,
    listState: LazyListState,
    currentCategoryFilter: String,
    currentDateFilter: String,
    explicitStartMillis: Long?,
    explicitEndMillis: Long?,
    unwantedWords: List<String>
) {
    val newsState by produceState(initialValue = emptyList<NewsItem>(), currentCategoryFilter) {
        value = getAllNews()
    }
    val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
    val filteredNews = newsState.filter { news ->
        val published = LocalDate.parse(news.publishedDate, formatter)
        val now = LocalDate.now()

        val matchesCategory = currentCategoryFilter == "Sve" || news.category == currentCategoryFilter
        val matchesQuick = when (currentDateFilter) {
            "Mjesec" -> published.month == now.month && published.year == now.year
            "Godina" -> published.year == now.year
            else     -> true
        }
        val matchesRange = if (explicitStartMillis != null && explicitEndMillis != null) {
            val start = Instant.ofEpochMilli(explicitStartMillis)
                .atZone(ZoneId.systemDefault()).toLocalDate()
            val end = Instant.ofEpochMilli(explicitEndMillis)
                .atZone(ZoneId.systemDefault()).toLocalDate()
            !published.isBefore(start) && !published.isAfter(end)
        } else true
        val matchesUnwanted = unwantedWords.none { bad ->
            news.title.contains(bad, ignoreCase = true)
                    || news.snippet.contains(bad, ignoreCase = true)
        }

        matchesCategory && matchesQuick && matchesRange && matchesUnwanted
    }

    LazyColumn(
        modifier = Modifier
            .testTag("news_list")
            .fillMaxWidth()
            .padding(8.dp),
        state = listState
    ) {
        if (filteredNews.isEmpty()) {
            item { MessageCard(currentCategoryFilter) }
        } else {
            items(filteredNews) { news ->
                if (news.isFeatured) FeaturedNewsCard(news, navController)
                else StandardNewsCard(news, navController)
            }
        }
    }
    LaunchedEffect(currentCategoryFilter) {
        listState.scrollToItem(0)
    }
}



