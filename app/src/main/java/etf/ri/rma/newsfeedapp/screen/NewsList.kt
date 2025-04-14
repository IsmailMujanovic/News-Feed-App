package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import etf.ri.rma.newsfeedapp.model.NewsItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewsList(newsItems: List<NewsItem>,
             listState: LazyListState,
             currentFilter: String,
             onCategoryChange: (String) -> Unit) {
    val categories = listOf("Politika", "Sport", "Nauka/Tehnologija", "Magazin", "Sve")
    val categoryTags = mapOf(
        "Politika" to "filter_chip_pol",
        "Sport" to "filter_chip_spo",
        "Nauka/Tehnologija" to "filter_chip_sci",
        "Magazin" to "filter_chip_none",
        "Sve" to "filter_chip_all"
    )

    Column(
        modifier = Modifier
            .statusBarsPadding()
    ) {
        FlowRow(
            modifier = Modifier
                .padding(16.dp, 0.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy((-5).dp),

        ) {
            categories.forEach { category ->
                val isSelected: Boolean = currentFilter == category
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        onCategoryChange(
                            if (currentFilter != category) category else "Sve"
                        )
                    },
                    label = { Text(category) },
                    modifier = Modifier.testTag(categoryTags[category] ?: "unknown_tag")
                )
            }
        }
        val filteredNews = newsItems.filter { it.category == currentFilter || currentFilter == "Sve" }
        LazyColumn(
            modifier = Modifier
                .testTag("news_list")
                .fillMaxWidth()
                .padding(8.dp),
            state = listState
        ) {
            if (filteredNews.isEmpty()) {
                item { MessageCard(currentFilter) }
            } else {
                items(filteredNews) { news ->
                    if (news.isFeatured) FeaturedNewsCard(news)
                    else StandardNewsCard(news)
                }
            }
        }
        LaunchedEffect(currentFilter) {
            listState.scrollToItem(0)
        }
    }
}



