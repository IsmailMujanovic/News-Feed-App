package etf.ri.rma.newsfeedapp.screen

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import etf.ri.rma.newsfeedapp.model.NewsItem
import androidx.compose.ui.unit.sp
import etf.ri.rma.newsfeedapp.data.NewsData
import androidx.compose.foundation.Image
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Composable
fun NewsDetailsScreen(
    navController: NavController,
    news: NewsItem,
    onBack: () -> Unit
) {
    BackHandler {
        onBack()
    }

    val tagsState by produceState(initialValue = emptyList<String>(), news.imageUrl) {
        value = NewsData.getImageTagsCached(news.imageUrl)
    }
    val similarState by produceState(initialValue = emptyList<NewsItem>(), news.uuid) {
        value = NewsData.getSimilarStoriesCached(news.uuid)
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var nextUrl by remember { mutableStateOf<String?>(null) }


    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(25.dp)
                    .height(50.dp)
                    .testTag("details_close_button")
            ) {
                Text("Zatvori detalje", fontSize = 20.sp)
            }
        }
    ) { innerPadding ->
        LazyColumn (
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
        ) {
            item {
                Text(
                    text = news.title,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.W800,
                    lineHeight = 42.sp,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("details_title")
                )
            }
            item {
                Text(
                    text = news.snippet,
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("details_snippet")
                )
            }
            item {
                Text(
                    text = "Kategorija: ${news.category}",
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("details_category")
                )
            }
            item {
                Text(
                    text = "Izvor: ${news.source}",
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("details_source")
                )
            }
            item {
                Text(
                    text = "Objavljeno: ${news.publishedDate}",
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("details_date")
                )
            }

            // News image
            item {
                if (!news.imageUrl.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(news.imageUrl),
                        contentDescription = "News image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(vertical = 8.dp)
                    )
                }
            }

            // Image tags
            item {
                if (tagsState.isNotEmpty()) {
                    Text(
                        text = "Oznake slike: " + tagsState.joinToString(", "),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                } else {
                    Text(
                        text = "Nema oznaka za ovu sliku.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            nextUrl = NewsData
                                .newsDAO
                                .getSimilarWithSource(news.uuid, news.source)
                            nextUrl?.let {
                                val intent = Intent(Intent.ACTION_VIEW, it.toUri())
                                context.startActivity(intent)
                            }
                        }
                    },
                    modifier = Modifier
                        .height(50.dp)
                        .fillMaxWidth()
                ) {
                    Text("Otvori sljedeću", fontSize = 20.sp)
                }
            }

            item { Spacer(Modifier.height(24.dp)) }

            item {
                Text(
                    text = "Povezane vijesti iz iste kategorije:",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    similarState.take(2).forEachIndexed { index, item ->
                        RecommendedNewsCard(
                            news = item,
                            navController = navController,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("related_news_title_${index + 1}")
                        )
                    }
                }
            }
        }
    }
}
