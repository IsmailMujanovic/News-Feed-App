package etf.ri.rma.newsfeedapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import kotlinx.coroutines.selects.select
import java.time.LocalDate
import java.time.Period

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewsList(newsItems: List<NewsItem>,
             listState: LazyListState,
             currentFilter: String,
             currentDateFilter: String,
             onCategoryChange: (String) -> Unit,
             onDateChange: (String) -> Unit) {
    val categories = listOf("Politika", "Sport", "Nauka/Tehnologija", "Magazin", "Sve")
    val dates = listOf("Godina", "Mjesec", "Nista")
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
            verticalArrangement = Arrangement.spacedBy((-5).dp)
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
        Row(
            modifier = Modifier
                .padding(16.dp, 0.dp)
                .fillMaxWidth(),
        ) {
            val isLastMonth: Boolean = currentDateFilter == "Mjesec"
            val isLastYear: Boolean = currentDateFilter == "Godina"
            FilterChip(
                selected = isLastMonth,
                onClick = {
                    onDateChange(
                        if (currentDateFilter != "Mjesec") "Mjesec" else "Nista"
                    )
                },
                label = { Text("U ovom mjesecu") },
                modifier = Modifier.testTag("filter_chip_date_month")
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilterChip(
                selected = isLastYear,
                onClick = {
                    onDateChange(
                        if (currentDateFilter != "Godina") "Godina" else "Nista"
                    )
                },
                label = { Text("U ovoj godini") },
                modifier = Modifier.testTag("filter_chip_date_year")
            )
        }
        val filteredNews = newsItems.filter {
            (it.category == currentFilter || currentFilter == "Sve") &&
            ((LocalDate.parse(it.publishedDate).month == LocalDate.now().month && currentDateFilter == "Mjesec"
            && LocalDate.parse(it.publishedDate).year == LocalDate.now().year) ||
            (LocalDate.parse(it.publishedDate).year == LocalDate.now().year && currentDateFilter == "Godina") ||
            currentDateFilter == "Nista")
        }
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



