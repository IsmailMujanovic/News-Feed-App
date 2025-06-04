package etf.ri.rma.newsfeedapp.screen

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import etf.ri.rma.newsfeedapp.data.FilterData
import etf.ri.rma.newsfeedapp.data.network.NewsDAO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewsFeedScreen(navController: NavController) {
    var initialized = false

    fun initialize() {
        if (!initialized) {
            CoroutineScope(Dispatchers.IO).launch {
                val newsDAO = NewsDAO()
                try {
                    newsDAO.fetchAllStoriesFromApi()
                    initialized = true
                } catch (e: Exception) {
                    Log.e("NewsData", "Failed to initialize news data: ${e.message}")
                }
            }
        }
    }

    val listState = rememberLazyListState()

    val savedState = navController.currentBackStackEntry?.savedStateHandle

    val currentCategoryFilter = savedState
        ?.getStateFlow("categoryFilter", "Sve")
        ?.collectAsState(initial = "Sve")?.value ?: "Sve"

    val currentDateFilter = savedState
        ?.getStateFlow("dateFilter", "Nista")
        ?.collectAsState(initial = "Nista")?.value ?: "Nista"

    val explicitStartMillis: Long? = savedState
        ?.getStateFlow("startDateMillis", null as Long?)
        ?.collectAsState(initial = null)?.value
    val explicitEndMillis: Long? = savedState
        ?.getStateFlow("endDateMillis", null as Long?)
        ?.collectAsState(initial = null)?.value

    val unwantedWords: List<String> = savedState
        ?.get<ArrayList<String>>("unwantedList")
        ?: emptyList()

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
            FilterData.categories.forEach { category ->
                val isSelected: Boolean = currentCategoryFilter == category
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        savedState?.set("categoryFilter", if (currentCategoryFilter != category) category else "Sve")                    },
                    label = { Text(category) },
                    modifier = Modifier.testTag(FilterData.categoryTags[category] ?: "unknown_tag")
                )
            }
            FilterChip(
                selected = false,
                onClick = {
                    savedState?.set("dateFilter", currentDateFilter)
                    navController.navigate("filters")
                },
                label = { Text("Više filtera ...") },
                modifier = Modifier.testTag("filter_chip_more")
            )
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
                    savedState?.set("dateFilter", if (currentDateFilter != "Mjesec") "Mjesec" else "Nista")
                },
                label = { Text("U ovom mjesecu") },
                modifier = Modifier.testTag("filter_chip_date_month")
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilterChip(
                selected = isLastYear,
                onClick = {
                    savedState?.set("dateFilter", if (currentDateFilter != "Godina") "Godina" else "Nista")
                },
                label = { Text("U ovoj godini") },
                modifier = Modifier.testTag("filter_chip_date_year")
            )
        }
        NewsList(
            navController = navController,
            listState = listState,
            currentCategoryFilter = currentCategoryFilter,
            currentDateFilter = currentDateFilter,
            explicitStartMillis = explicitStartMillis,
            explicitEndMillis = explicitEndMillis,
            unwantedWords = unwantedWords
        )
    }
}